package com.falcon.jhas.integration;

import com.falcon.jhas.domain.UnitOfMeasure;
import com.falcon.jhas.repository.UnitOfMeasureRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

public class UnitOfMeasureIntegrationTest extends AbstractMongoContainerTest {

    @Autowired
    private UnitOfMeasureRepo repo;

    @Test
    public void shouldSaveSuccessfully() {
        UnitOfMeasure uom = UnitOfMeasure.createBaseObject("uomTest1", "ut1");

        UnitOfMeasure savedUnit = repo.save(uom).block();

        assertThat(savedUnit.getName()).isEqualTo("uomTest1");
        assertThat(savedUnit.getShortcut()).isEqualTo("ut1");
    }
}
