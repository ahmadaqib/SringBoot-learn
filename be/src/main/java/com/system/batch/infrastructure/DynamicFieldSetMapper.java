package com.system.batch.infrastructure;

import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

import java.util.LinkedHashMap;
import java.util.Map;

public class DynamicFieldSetMapper implements FieldSetMapper<Map<String, String>> {
    @Override
    public Map<String, String> mapFieldSet(FieldSet fieldSet) throws BindException {
        Map<String, String> map = new LinkedHashMap<>();
        String[] names = fieldSet.getNames();
        
        for (int i = 0; i < fieldSet.getFieldCount(); i++) {
            String key = (names != null && names.length > i && names[i] != null && !names[i].isEmpty()) 
                            ? names[i] 
                            : "column_" + i;
            map.put(key, fieldSet.readString(i));
        }
        return map;
    }
}
