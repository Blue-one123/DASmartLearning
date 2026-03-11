package com.smartlearning;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestEntity {
    private Long id;
    private String name;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}

public class LombokTest {
    
    @Test
    public void testLombokWorks() {
        TestEntity entity = new TestEntity();
        entity.setId(1L);
        entity.setName("Test");
        
        assertEquals(1L, entity.getId());
        assertEquals("Test", entity.getName());
    }
}
