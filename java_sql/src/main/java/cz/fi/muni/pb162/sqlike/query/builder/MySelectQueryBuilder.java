package cz.fi.muni.pb162.sqlike.query.builder;

import cz.fi.muni.pb162.sqlike.data.database.MyDatabase;
import cz.fi.muni.pb162.sqlike.query.MySelectQuery;
import cz.fi.muni.pb162.sqlike.query.Query;
import cz.fi.muni.pb162.sqlike.query.builder.field.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Bilds querry for select
 * ipmlements logic for following problem
 * we have two options to call select:
 * either selectFrom() ... in this case we have to prvide table name and no columns
 * or select() ... we have to provide columns and also have to call ... from() ... with table name
 *
 * @author Stanislav Vallus
 */
public class MySelectQueryBuilder implements SelectQueryBuilder{

    private List<Field> selectFields = null;
    private Field fromTable = null;
    private Condition whereCondition = null;
    private List<Field> groupByFields = null;
    private Condition havingCondition = null;
    private List<OrderedField> orderByFields = null;
    private Integer limit = null;
    private Integer offset = null;
    private String fileName = null;
    private String delimiter = ",";
    private Boolean withHeader = true;
    private String charsetName = "UTF-8";




    @Override
    public SelectQueryBuilder select(Field... columns) {
        if (this.selectFields != null) {
            return null;
        }
        Objects.requireNonNull(columns, "Columns array cannot be null in select()");

        List<Field> validColumns = Stream.of(columns)
                .filter(Objects::nonNull)
                .toList();

        if (validColumns.isEmpty()) {
            System.err.println("Warning: select() called with no valid fields.");
            return null;
        }

        this.selectFields = new ArrayList<>(validColumns);
        return this;
    }

    @Override
    public SelectQueryBuilder from(Field tableName) {
        if (this.fromTable != null) {
            return null;
        }
        Objects.requireNonNull(tableName, "Table name field cannot be null in from()");
        if (tableName.getFieldClass() != MyFieldClass.TABLE) {
            throw new IllegalArgumentException("Argument to from() must be a Table field.");
        }

        this.fromTable = tableName;
        return this;
    }

    @Override
    public SelectQueryBuilder selectFrom(Field tableName) {
        if (this.fromTable != null || this.selectFields != null) {
            return null;
        }
        Objects.requireNonNull(tableName, "Table name field cannot be null in selectFrom()");
        if (tableName.getFieldClass() != MyFieldClass.TABLE) {
            throw new IllegalArgumentException("Argument to selectFrom() must be a Table field.");
        }

        this.fromTable = tableName;
        this.selectFields = new ArrayList<>();
        return this;
    }

    @Override
    public SelectQueryBuilder limit(int limit) {
        if (this.limit != null) {
            return null;
        }
        if (limit < 0) {
            throw new IllegalArgumentException("LIMIT value cannot be negative.");
        }
        this.limit = limit;
        return this;
    }

    @Override
    public SelectQueryBuilder offset(int offset) {
        if (this.offset != null) {
            return null;
        }
        if (offset < 0) {
            throw new IllegalArgumentException("OFFSET value cannot be negative.");
        }
        this.offset = offset;
        return this;
    }

    @Override
    public SelectQueryBuilder orderBy(OrderedField... fields) {
        if (this.orderByFields != null) {
            return null;
        }
        Objects.requireNonNull(fields, "Fields array cannot be null in orderBy()");

        List<OrderedField> validFields = Stream.of(fields)
                .filter(Objects::nonNull)
                .toList();

        if (validFields.isEmpty()) {
            return this;
        }

        this.orderByFields = new ArrayList<>(validFields);
        return this;
    }

    @Override
    public SelectQueryBuilder where(Condition condition) {
        this.whereCondition = Objects.requireNonNull(condition, "Condition cannot be null in where()");
        return this;
    }

    @Override
    public SelectQueryBuilder groupBy(Field... fields) {
        Objects.requireNonNull(fields, "Fields array cannot be null in groupBy()");
        List<Field> validFields = Stream.of(fields)
                .filter(Objects::nonNull)
                .toList();

        if (validFields.isEmpty()) {
            return this;
        }
        this.groupByFields = new ArrayList<>(validFields);
        return this;
    }

    @Override
    public SelectQueryBuilder having(Condition condition) {
        if (this.groupByFields == null || this.groupByFields.isEmpty()) {
            throw new IllegalStateException("HAVING clause requires a GROUP BY clause to be set first.");
        }

        this.havingCondition = Objects.requireNonNull(condition, "Condition cannot be null in having()");
        return this;
    }


    @Override
    public Query build() {

        if (this.fromTable == null) {
            return null;
        }

        if (this.selectFields == null) {
            return null;
        }

        boolean isSelectAll = selectFields.isEmpty();

        if (this.havingCondition != null && (this.groupByFields == null || this.groupByFields.isEmpty())) {
            System.err.println("Build validation failed: HAVING without GROUP BY.");
            return null;
        }

        String tableName = fromTable.getFieldName();

        return new MySelectQuery(
                tableName,
                this.selectFields,
                isSelectAll,
                this.whereCondition,
                this.groupByFields,
                this.havingCondition,
                this.orderByFields,
                this.limit,
                this.offset,
                this.fileName,
                this.delimiter,
                this.withHeader,
                this.charsetName
        );
    }

    @Override
    public SelectQueryBuilder exportToCsv(String fileName) {
        this.fileName = fileName;
        return this;
    }

    @Override
    public SelectQueryBuilder exportToCsv(String fileName, String delimiter) {
        this.fileName = fileName;
        this.delimiter = delimiter;
        return this;
    }

    @Override
    public SelectQueryBuilder exportToCsv(String fileName, String delimiter, boolean withHeader) {
        this.fileName = fileName;
        this.delimiter = delimiter;
        this.withHeader = withHeader;
        return this;
    }

    @Override
    public SelectQueryBuilder exportToCsv(String fileName, String delimiter, boolean withHeader, String charsetName) {
        this.fileName = fileName;
        this.delimiter = delimiter;
        this.withHeader = withHeader;
        this.charsetName = charsetName;
        return this;
    }
}
