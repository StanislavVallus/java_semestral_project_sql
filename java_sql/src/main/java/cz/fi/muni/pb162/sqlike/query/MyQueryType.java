package cz.fi.muni.pb162.sqlike.query;

/**
 * represents queryTypes
 *
 * @author Stanislav Vallus
 */
public enum MyQueryType implements QueryType{
    SELECT,
    INSERT,
    CREATE_TABLE,
    DROP_TABLE,
    ALTER_TABLE_ADD_COLUMN,
    ALTER_TABLE_RENAME_TABLE,
    ALTER_TABLE_DROP_COLUMN,
    UPDATE,
    DELETE,
    CREATE_INDEX;
    @Override
    public String getQueryTypeName() {
        return this.toString();
    }
}
