package com.icthh.xm.ms.timeline.service.tenant.provisioner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.icthh.xm.commons.config.XmCommonsApplicationProperties;
import com.icthh.xm.commons.config.client.repository.TenantConfigRepository;
import com.icthh.xm.commons.config.domain.Configuration;
import com.icthh.xm.commons.gen.model.Tenant;
import com.icthh.xm.ms.timeline.config.ApplicationProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class TenantDomainEventTopicsProvisionerUnitTest {

    private static final String PATH = "/config/tenants/{tenantName}/timeline/default-topic-consumers.yml";

    @Mock
    private TenantConfigRepository tenantConfigRepository;
    @Mock
    private ApplicationProperties applicationProperties;
    @Captor
    private ArgumentCaptor<List<Configuration>> configurations;

    @Test
    public void testCreateTenantWritesTopicsOfCreatedTenant() {
        when(applicationProperties.getTenant()).thenReturn(new XmCommonsApplicationProperties.TenantProvisioning());
        when(applicationProperties.getDomainEventTopicsPathPattern()).thenReturn(PATH);

        new TenantDomainEventTopicsProvisioner(tenantConfigRepository, applicationProperties)
            .createTenant(new Tenant().tenantKey("NEWTENANT"));

        verify(tenantConfigRepository).createConfigsFullPath(eq("NEWTENANT"), configurations.capture());
        assertThat(configurations.getValue()).extracting(Configuration::getPath).containsExactly(PATH);
        assertThat(configurations.getValue().getFirst().getContent())
            .contains("\"event.newtenant.db\"", "\"event.newtenant.web\"", "\"event.newtenant.lep\"")
            .doesNotContain("autoCreateTopic: null");
    }
}
