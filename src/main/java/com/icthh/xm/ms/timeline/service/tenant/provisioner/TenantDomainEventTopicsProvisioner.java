package com.icthh.xm.ms.timeline.service.tenant.provisioner;

import static com.icthh.xm.commons.config.domain.Configuration.of;
import static com.icthh.xm.ms.timeline.config.Constants.TOPIC_CONFIG_EVENT_FORMAT;
import static java.nio.charset.StandardCharsets.UTF_8;

import com.icthh.xm.commons.config.client.repository.TenantConfigRepository;
import com.icthh.xm.commons.gen.model.Tenant;
import com.icthh.xm.commons.tenant.YamlMapperUtils;
import com.icthh.xm.commons.tenantendpoint.provisioner.TenantConfigProvisioner;
import com.icthh.xm.commons.tenantendpoint.provisioner.TenantProvisioner;
import com.icthh.xm.commons.topic.domain.TopicConfig;
import com.icthh.xm.commons.topic.domain.TopicConsumersSpec;
import com.icthh.xm.ms.timeline.config.ApplicationProperties;
import com.icthh.xm.ms.timeline.config.Constants;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class TenantDomainEventTopicsProvisioner implements TenantProvisioner {

    private final TenantConfigRepository tenantConfigRepository;
    private final ApplicationProperties applicationProperties;
    private final ObjectMapper mapper = YamlMapperUtils.yamlDefaultMapper();

    @Override
    public void createTenant(Tenant tenant) {
        TenantConfigProvisioner.builder()
            .tenantConfigRepository(tenantConfigRepository)
            .createDefaultConfigs(applicationProperties.getTenant().isCreateDefaultConfigs())
            .configReadOnly(applicationProperties.getTenant().isConfigReadOnly())
            .configuration(of().path(applicationProperties.getDomainEventTopicsPathPattern())
                .content(getTopicConsumerSpec(tenant.getTenantKey()))
                .build())
            .build()
            .createTenant(tenant);
    }

    @Override
    public void manageTenant(String tenantKey, String state) {
    }

    @Override
    public void deleteTenant(String tenantKey) {
    }

    @SneakyThrows
    private String getTopicConsumerSpec(String tenantKey) {
        String json = IOUtils.toString(new ClassPathResource(Constants.TOPIC_CONFIG_PATH).getInputStream(), UTF_8);
        TopicConsumersSpec topicConsumersSpec = mapper.readValue(json, TopicConsumersSpec.class);
        Objects.requireNonNull(topicConsumersSpec, String.format("Unable to obtain mapping metadata for %s!", TopicConsumersSpec.class));

        List<TopicConfig> topics = topicConsumersSpec.getTopics();
        Objects.requireNonNull(topics, String.format("Unable to obtain mapping metadata for %s!", TopicConfig.class));

        topics.forEach(topic -> {
            String topicName = String.format(TOPIC_CONFIG_EVENT_FORMAT, tenantKey.toLowerCase(), topic.getKey());
            topic.setTopicName(topicName);
        });
        return mapper.writeValueAsString(topicConsumersSpec);
    }
}
