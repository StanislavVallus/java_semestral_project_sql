package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyCreateTableQuery;
import cz.fi.muni.pb162.sqlike.query.Query;

import java.util.ArrayList;
import java.util.List;


/**
 * Builds querry for Create table
 *
 * @author Stanislav Vallus
 */
public class MyCreateTableQueryBuilder implements CreateTableQueryBuilder {
    private String tableName;
    private final List<String> columnsNames = new ArrayList<>();
    private final List<String> columnsTypes = new ArrayList<>();
    private String primaryKey;

    @Override
    public CreateTableQueryBuilder createTable(String tableName) {
        if (this.tableName != null) {
            return null;
        }
        this.tableName = tableName;
        return this;
    }

    @Override
    public CreateTableQueryBuilder column(String columnName, String dataType) {
        if (columnName == null || dataType == null)  {
            return this;
        }
        columnsNames.add(columnName);
        columnsTypes.add(dataType);
        return this;
    }

    @Override
    public CreateTableQueryBuilder primaryKey(String columnName) {
        if (this.primaryKey != null) {
            return null;
        }
        this.primaryKey = columnName;
        return this;
    }

    /**
     * fails if name is empty ofr null, if there are no columns or no primary key
     *
     * @return MyCreateTableQuery
     */
    @Override
    public Query build() {
        if (tableName == null || tableName.isEmpty()) {
            return null;
        }
        if (columnsNames.isEmpty()) {
            return null;
        }
        if (primaryKey == null) {
            return null;
        }
        return new MyCreateTableQuery(tableName, columnsNames.toArray(new String[0]), columnsTypes.toArray(new String[0]), primaryKey);
    }
}
