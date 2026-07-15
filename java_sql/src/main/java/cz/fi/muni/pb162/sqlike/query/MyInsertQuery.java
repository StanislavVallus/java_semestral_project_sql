package cz.fi.muni.pb162.sqlike.query;


import java.util.List;

/**
 * @author Stanislav Vallus
 */
public class MyInsertQuery extends MyAbstractQuery{
    private final String tableName;
    private final String[] columns;
    private final List<Object[]> values;

    public MyInsertQuery(String tableName, String[] columns, List<Object[]> values){
        this.tableName = tableName;
        this.columns = columns;
        this.values = values;
    }

    public String getTableName() {
        return tableName;
    }
    public List<Object[]> getValues() {
        return values;
    }
    public String[] getColumns() {
        return columns;
    }

    @Override
    public String toSqlString() {
        StringBuilder str = new StringBuilder("INSERT INTO ").append(tableName);

        if (columns != null && columns.length > 0) {
            str.append(" (").append(String.join(", ", columns)).append(")");
        }

        str.append(" VALUES ");

        for (Object[] objects : values) {
            str.append("(");
            for (Object obj : objects) {
                if(obj instanceof Integer || obj instanceof Double) {
                    str.append(obj).append(", ");
                } else {
                    str.append("'").append(obj).append("'").append(", ");
                }
            }
            str.append("), ");
        }
        str.append(";");
        String result = str.toString().replace("), ;", ");");
        return result.replace(", )", ")");
    }

    @Override
    public MyQueryType getQueryType() {
        return MyQueryType.INSERT;
    }
}
