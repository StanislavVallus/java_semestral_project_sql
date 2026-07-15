package cz.fi.muni.pb162.sqlike.query;


import cz.fi.muni.pb162.sqlike.query.builder.field.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author Stanislav Vallus
 */
public class MySelectQuery extends MyAbstractQuery{
    private final String tableName;
    private final List<Field> selectFields;
    private final boolean selectAll;

    private final Condition whereCondition;
    private final List<Field> groupByFields;
    private final Condition havingCondition;
    private final List<OrderedField> orderByFields;
    private final Integer limit;
    private final Integer offset;
    private final String fileName;
    private final String delimiter;
    private final Boolean withHeader;
    private final String charsetName;

    public MySelectQuery(String tableName, List<Field> selectFields, boolean selectAll,
                         Condition whereCondition, List<Field> groupByFields, Condition havingCondition,
                         List<OrderedField> orderByFields, Integer limit, Integer offset, String fileName,
                         String delimiter, Boolean withHeader, String charsetName) {

        this.tableName = Objects.requireNonNull(tableName, "Table name cannot be null");
        this.selectFields = (selectFields != null) ? List.copyOf(selectFields) : List.of();
        this.selectAll = selectAll;
        this.whereCondition = whereCondition;
        this.groupByFields = (groupByFields != null && !groupByFields.isEmpty()) ? List.copyOf(groupByFields) : null;
        this.havingCondition = havingCondition;
        this.orderByFields = (orderByFields != null && !orderByFields.isEmpty()) ? List.copyOf(orderByFields) : null;
        this.limit = limit;
        this.offset = offset;
        this.fileName = fileName;
        this.delimiter = delimiter;
        this.withHeader = withHeader;
        this.charsetName = charsetName;
    }

    public List<Field> getSelectFields() {
        return selectFields;
    }
    public boolean isSelectAll() {
        return selectAll;
    }
    public String getTableName() { return tableName; }
    public Condition getWhereCondition() { return whereCondition; }
    public List<Field> getGroupByFields() { return groupByFields; }
    public Condition getHavingCondition() { return havingCondition; }
    public List<OrderedField> getOrderByFields() { return orderByFields; }
    public Integer getLimit() { return limit; }
    public Integer getOffset() { return offset; }
    public String getFileName() {return fileName; }
    public String getDelimiter() {return delimiter; }
    public Boolean getWithHeader() {return withHeader; }
    public String getCharsetName() {return charsetName; }


    @Override
    public String toSqlString() {
        StringBuilder sql = new StringBuilder("SELECT ");

        if (selectAll) {
            sql.append("*");
        } else {
            String columnsSql = this.selectFields.stream()
                    .map(f -> {
                        if (f instanceof AggregateField af) return af.toString();
                        if (f instanceof SimpleColumnField scf) return scf.toString();
                        System.err.println("Warning: Unknown Field type in select list for SQL string: " + f.getClass().getName());
                        return f.getFieldName();

                    })
                    .collect(Collectors.joining(", "));
            sql.append(columnsSql);
        }

        sql.append(" FROM ").append(tableName);


        if (whereCondition != null) {
            sql.append(" WHERE ").append(whereCondition);
        }

        if (groupByFields != null && !groupByFields.isEmpty()) {
            sql.append(" GROUP BY ");
            String groupBySql = groupByFields.stream()
                    .map(Field::getFieldName)
                    .collect(Collectors.joining(", "));
            sql.append(groupBySql);
        }

        if (havingCondition != null) {
            sql.append(" HAVING ").append(havingCondition);
        }

        if (orderByFields != null && !orderByFields.isEmpty()) {
            sql.append(" ORDER BY ");
            String orderBySql = orderByFields.stream()
                    .map(of -> {
                        if (of instanceof SimpleColumnField scf) return scf.getOrderBySqlRepresentation();
                        return of.getFieldName() + (of.isAscending().orElse(true) ? "" : " DESC");
                    })
                    .collect(Collectors.joining(", "));
            sql.append(orderBySql);
        }

        if (limit != null) {
            sql.append(" LIMIT ").append(limit);
        }

        if (offset != null) {
            sql.append(" OFFSET ").append(offset);
        }

        sql.append(";");

        return sql.toString();
    }


    @Override
    public MyQueryType getQueryType() {
        return MyQueryType.SELECT;
    }
}

