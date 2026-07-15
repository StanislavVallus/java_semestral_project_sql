package cz.fi.muni.pb162.sqlike.query;

import cz.fi.muni.pb162.sqlike.query.builder.field.OrderedField;

import java.util.Objects;

/**
 * Represents a CREATE INDEX query.
 * @author Timotej Martykan
 */
public class MyCreateIndexQuery extends MyAbstractQuery {
    private final String indexName;
    private final String tableName;
    private final OrderedField indexedColumn; // Interface only has one column

    /**
     * Creates a new MyCreateIndexQuery.
     * @param indexName Name of the index.
     * @param tableName Name of the table to create index on.
     * @param indexedColumn The column to index, including ordering.
     */
    public MyCreateIndexQuery(String indexName, String tableName, OrderedField indexedColumn) {
        this.indexName = Objects.requireNonNull(indexName, "Index name cannot be null");
        this.tableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        this.indexedColumn = Objects.requireNonNull(indexedColumn, "Indexed column field cannot be null");
    }

    public String getIndexName() {
        return indexName;
    }

    public String getTableName() {
        return tableName;
    }

    public OrderedField getIndexedColumn() {
        return indexedColumn;
    }

    @Override
    public String toSqlString() {
        StringBuilder sql = new StringBuilder("CREATE INDEX ");
        sql.append(indexName);
        sql.append(" ON ");
        sql.append(tableName);
        sql.append(" (");
        String colSql = indexedColumn.getFieldName();

        if (indexedColumn.isAscending().isPresent()) {
            colSql += indexedColumn.isAscending().get() ? " ASC" : " DESC";
        } else {
            colSql += " ASC";
        }

        sql.append(colSql);
        sql.append(");");
        return sql.toString();
    }

    @Override
    public QueryType getQueryType() {
        return MyQueryType.CREATE_INDEX;
    }
}
