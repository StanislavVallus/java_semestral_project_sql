package cz.fi.muni.pb162.sqlike.query.builder.field;

/**
 * Enum implementing FieldClass to categorize fields.
 * @author Timotej Martykan
 */

public enum MyFieldClass implements FieldClass {
    COLUMN,
    AGGREGATE,
    TABLE;

    @Override
    public String getName() {
        return this.name();
    }

    @Override
    public Boolean isAggregate() {
        return this == AGGREGATE;
    }
}
