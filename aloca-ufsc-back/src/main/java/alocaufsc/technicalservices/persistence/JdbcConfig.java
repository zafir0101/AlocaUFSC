package alocaufsc.technicalservices.persistence;

import alocaufsc.domain.MarkableAsOld;
import alocaufsc.domain.entities.Entity;
import org.postgresql.util.PGobject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.relational.core.mapping.event.AfterConvertCallback;
import org.springframework.data.relational.core.mapping.event.AfterSaveCallback;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Configuration
public class JdbcConfig extends AbstractJdbcConfiguration {

    @Override
    protected List<?> userConverters() {
        return List.of(new PGobjectToStringConverter(),
                new EntitySetToIntegerConverter(),
                new IntegerToEntitySetConverter());
    }
    @Bean
    AfterConvertCallback<Object> markAsOldAfterConvert() {
        return aggregate -> {
            if (aggregate instanceof MarkableAsOld markable) {
                markable.markAsOld();
            }
            return aggregate;
        };
    }

    @Bean
    AfterSaveCallback<Object> markAsOldAfterSave() {
        return aggregate -> {
            if (aggregate instanceof MarkableAsOld markable) {
                markable.markAsOld();
            }
            return aggregate;
        };
    }

    static class PGobjectToStringConverter implements Converter<PGobject, String> {
        @Override
        public String convert(PGobject source) {
            return source.getValue();
        }
    }

    @WritingConverter
    static class EntitySetToIntegerConverter implements Converter<Set<Entity>, Integer> {
        @Override
        public Integer convert(Set<Entity> source) {
            if (source == null || source.isEmpty()) {
                return 0;
            }
            int mask = 0;
            for (Entity entity : source) {
                mask |= (1 << entity.ordinal());
            }
            return mask;
        }
    }

    @ReadingConverter
    static class IntegerToEntitySetConverter implements Converter<Integer, Set<Entity>> {
        @Override
        public Set<Entity> convert(Integer source) {
            if (source == null || source == 0) {
                return EnumSet.noneOf(Entity.class);
            }
            Set<Entity> result = EnumSet.noneOf(Entity.class);
            for (Entity entity : Entity.values()) {
                if ((source & (1 << entity.ordinal())) == (1 << entity.ordinal())) {
                    result.add(entity);
                }
            }
            return result;
        }
    }
}
