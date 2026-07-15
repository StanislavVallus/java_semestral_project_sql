package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.query.MyCreateIndexQuery;
import cz.fi.muni.pb162.sqlike.query.Query;
import cz.fi.muni.pb162.sqlike.query.builder.field.OrderedField;

import java.util.Objects;

/**
 * Builder implementation for CREATE INDEX queries.
 * @author Timotej Martykan
 */
public class MyCreateIndexQueryBuilder implements CreateIndexQueryBuilder {
    private String indexName = null;
    private String tableName = null;
    private OrderedField indexedColumn = null;

    @Override
    public CreateIndexQueryBuilder createIndex(String indexName) {
        if (this.indexName != null) {
            throw new IllegalStateException("createIndex() can only be called once.");
        }
        this.indexName = Objects.requireNonNull(indexName, "Index name cannot be null");
        if (indexName.isBlank()) throw new IllegalArgumentException("Index name cannot be blank");
        return this;
    }

    @Override
    public CreateIndexQueryBuilder on(String tableName, OrderedField field) {
        if (this.tableName != null || this.indexedColumn != null) {
            throw new IllegalStateException("on() can only be called once.");
        }
        this.tableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        if (tableName.isBlank()) {
            throw new IllegalArgumentException("Table name cannot be blank");
        }

        this.indexedColumn = Objects.requireNonNull(field, "Indexed column field cannot be null");
        return this;
    }

    @Override
    public Query build() {
        if (indexName == null || tableName == null || indexedColumn == null) {
            return null;
        }
        return new MyCreateIndexQuery(indexName, tableName, indexedColumn);
    }
}
