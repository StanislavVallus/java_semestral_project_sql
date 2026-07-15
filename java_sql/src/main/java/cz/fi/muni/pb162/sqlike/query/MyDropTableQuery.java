package cz.fi.muni.pb162.sqlike.query;


/**
 * @author Stanislav Vallus
 */
public class MyDropTableQuery extends MyAbstractQuery{
    private final String tableName;
    public MyDropTableQuery(String tableName) {
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }

    public String toSqlString() {
        StringBuilder str = new StringBuilder("DROP TABLE ").append(tableName).append(";");
        return str.toString();
    }

    public MyQueryType getQueryType() {
        return MyQueryType.DROP_TABLE;
    }
}

