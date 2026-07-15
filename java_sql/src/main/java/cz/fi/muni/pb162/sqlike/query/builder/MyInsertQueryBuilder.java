package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyInsertQuery;
import cz.fi.muni.pb162.sqlike.query.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Builds querry for Insert
 *
 * @author Stanislav Vallus
 */
public class MyInsertQueryBuilder implements InsertQueryBuilder{
    private String tableName;
    private final List<String> columns = new ArrayList<>();
    private final List<Object[]> values = new ArrayList<>();

    @Override
    public InsertQueryBuilder insertInto(String table, String... columns) {
        if(this.tableName != null) {
            return null;
        }
        this.tableName = table;
        Collections.addAll(this.columns, columns);
        return this;
    }

    @Override
    public InsertQueryBuilder values(Object... columns) {
        List<Object> oneRow = new ArrayList<>();
        Collections.addAll(oneRow, columns);
        this.values.add(oneRow.toArray(new Object[0]));
        return this;
    }

    /**
     *
     * @return null if name == null/empty, values of columns are empty
     */
    @Override
    public Query build() {
        if (tableName == null || tableName.isEmpty()) {
            return null;
        }
        if (columns.isEmpty() || values.isEmpty()) {
            return null;
        }
        for (Object[] row : values) {
            if (row == null || row.length != columns.size()) {
                return null;
            }
        }
        return new MyInsertQuery(tableName, columns.toArray(new String[0]), values);
    }
}
