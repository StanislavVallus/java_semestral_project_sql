package cz.fi.muni.pb162.sqlike.query.builder;


import cz.fi.muni.pb162.sqlike.query.MyDropTableQuery;
import cz.fi.muni.pb162.sqlike.query.Query;

/**
 * Builder for drop table query
 *
 * @author Stanislav Vallus
 */
public class MyDropTableQueryBuilder implements DropTableQueryBuilder{
    private String tableName;
    @Override
    public DropTableQueryBuilder dropTable(String name) {
        if (this.tableName != null) {
            return null;
        }
        this.tableName = name;
        return this;
    }

    /**
     * faild if name is empty of null
     *
     * @return MyDropTableQuery
     */
    @Override
    public Query build() {
        if (tableName == null || tableName.isEmpty()) {
            return null;
        }
        return new MyDropTableQuery(tableName);
    }
}
