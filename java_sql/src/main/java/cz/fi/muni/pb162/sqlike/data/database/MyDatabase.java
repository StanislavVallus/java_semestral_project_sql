package cz.fi.muni.pb162.sqlike.data.database;

import cz.fi.muni.pb162.sqlike.data.table.MyColumn;
import cz.fi.muni.pb162.sqlike.data.table.MyTable;
import cz.fi.muni.pb162.sqlike.data.table.Table;
import cz.fi.muni.pb162.sqlike.data.table.row.MyRow;
import cz.fi.muni.pb162.sqlike.data.table.row.Row;
import cz.fi.muni.pb162.sqlike.data.table.value.MyValue;
import cz.fi.muni.pb162.sqlike.data.table.value.Value;
import cz.fi.muni.pb162.sqlike.data.type.MyType;
import cz.fi.muni.pb162.sqlike.query.*;
import cz.fi.muni.pb162.sqlike.query.builder.field.*;
import cz.fi.muni.pb162.sqlike.query.result.*;


import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Database contanins List of Tables and name
 * except methods getName and getTables it changes the equals Method and hashCode
 * It provides execute to execute querries over database and logic for eqach query
 *
 * @author Stanislav Vallus
 */
public class MyDatabase implements Database{
    private final String name;
    private final List<MyTable> tables;
    private final Map<String, IndexDefinition> indexes = new HashMap<>();


    public MyDatabase(String name) {
        this.name = name;
        this.tables = new ArrayList<>();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        MyDatabase otherDatabase = (MyDatabase) obj;
        return otherDatabase.getName().equals(getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName());
    }

    @Override
    public QueryResult execute(Query query) {
        return switch (query.getQueryType()) {
            case MyQueryType.CREATE_TABLE -> {
                MyCreateTableQuery createTableQuery = (MyCreateTableQuery) query;
                yield createTable(
                        createTableQuery.getTableName(),
                        createTableQuery.getColumnNames(),
                        createTableQuery.getColumnTypes(),
                        createTableQuery.getPrimaryKey()
                );
            }
            case MyQueryType.DROP_TABLE -> {
                MyDropTableQuery dropTableQuery = (MyDropTableQuery) query;
                yield dropTable(dropTableQuery.getTableName());
            }
            case MyQueryType.INSERT -> {
                MyInsertQuery insertQuery = (MyInsertQuery) query;
                yield insertToTable(insertQuery.getTableName(), insertQuery.getColumns(), insertQuery.getValues());
            }
            case MyQueryType.SELECT -> {
                MySelectQuery selectQuery = (MySelectQuery) query;
                yield selectFromTable(selectQuery);
            }

            case MyQueryType.ALTER_TABLE_ADD_COLUMN,
                 MyQueryType.ALTER_TABLE_RENAME_TABLE,
                 MyQueryType.ALTER_TABLE_DROP_COLUMN -> {
                MyAlterTableQuery alterQuery = (MyAlterTableQuery) query;
                yield alterTable(alterQuery);
            }

            case MyQueryType.UPDATE -> {
                MyUpdateQuery updateQuery = (MyUpdateQuery) query;
                yield updateTable(
                        updateQuery.getTargetTable(),
                        updateQuery.getSetAssignments(),
                        updateQuery.getWhereCondition()
                );
            }

            case MyQueryType.DELETE -> {
                MyDeleteQuery deleteQuery = (MyDeleteQuery) query;
                yield deleteFromTable(
                        deleteQuery.getTargetTable(),
                        deleteQuery.getWhereCondition()
                );
            }

            case MyQueryType.CREATE_INDEX -> {
                MyCreateIndexQuery createIndexQuery = (MyCreateIndexQuery) query;
                yield createIndex(
                        createIndexQuery.getIndexName(),
                        createIndexQuery.getTableName(),
                        createIndexQuery.getIndexedColumn()
                );
            }

            default -> {
                String queryTypeName = (query.getQueryType() != null) ?
                        query.getQueryType().getQueryTypeName() : "UNKNOWN";
                yield new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.unsupportedQueryType(queryTypeName)));

            }
        };
    }

    /**
     * Takes following params, and creates a table with given columnNames and columnTypes.
     * Created table is added to database.
     * It gives an ERROR if
     * - table with given name already is contained in database
     * - columnNames and columnTypes doesn't match lengthwise
     * - there is invalid columnType in columnTypes
     * - there is not primary key among columns
     * otherwise returns OK
     *
     * @param name name of Table
     * @param columnNames names of columns
     * @param columnTypes types of columns
     * @param primaryKey name of primaryKeycolumn
     * @return MyQueryResult
     */
    public MyQueryResult createTable(String name, String[] columnNames ,String[] columnTypes, String primaryKey) {
        for(MyTable table : tables) {
            if(table.getName().equals(name)) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.tableAlreadyExists(name)));
            }
        }
        if (columnNames.length == 0 || columnNames.length != columnTypes.length) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.insertFailed()));
        }

        MyTable table = new MyTable(name);
        for (int i = 0; i < columnNames.length; ++i) {
            MyColumn column = new MyColumn(columnNames[i], columnTypes[i]);
            if (column.getType() == null) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.insertFailed()));
            }
            if (columnNames[i].equals(primaryKey)) {
                column.setIsPrimaryKeyColumn(true);
            }
            table.addColumn(column);
        }
        if(table.getPrimaryKeyColumnName() == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.insertFailed()));
        }
        tables.add(table);
        return  new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0,
                Optional.empty());
    }

    /**
     * Drops table form given database
     * It is implemented as removing table from list of tables
     * It gives ERROR if there is no matching table in list of all tables in database
     * otherwise returns OK
     *
     * @param tableName table name
     * @return MyQueryResult
     */
    public MyQueryResult dropTable(String tableName) {
        for(Table table : tables) {
            if(table.getName().equals(tableName)) {
                tables.remove(table);
                return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0, Optional.empty());
            }
        }
        return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                Optional.of(QueryResultMessages.insertFailed()));
    }

    /**
     * Finds the table to insert given values and does so
     * It fails if
     * - there is no table to insert values to
     * - insertion fails for whatever reason, such as same id twice, of unmatching columns and row lenght
     *
     * @param tableName tableName
     * @param columns names of columns
     * @param values values
     * @return MyQueryResult
     */
    public MyQueryResult insertToTable(String tableName, String[] columns, List<Object[]> values) {
        MyTable targetTable = null;
        for (MyTable table : tables) {
            if (table.getName().equals(tableName)) {
                targetTable = table;
                break;
            }
        }

        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }

        MyColumn[] tableSchema = targetTable.getColumns();
        Map<String, MyColumn> tableColumnMap = Arrays.stream(tableSchema)
                .collect(Collectors.toMap(MyColumn::getName, col -> col));

        if (columns == null || columns.length == 0) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of("INSERT query must specify columns."));
        }
        if (values == null || values.isEmpty()) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of("INSERT query must provide values."));
        }

        for (String queryColName : columns) {
            if (!tableColumnMap.containsKey(queryColName)) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of("Column '" + queryColName + "' not found in table '" + tableName + "'."));
            }
        }

        for (Object[] rowData : values) {
            if (rowData == null || rowData.length != columns.length) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.insertFailed() + " Mismatched number of values for columns provided."));
            }
        }


        List<MyRow> rowsToInsert = new ArrayList<>();
        try {
            for (Object[] rowValues : values) {

                Map<String, Object> providedValuesMap = new HashMap<>();
                for (int i = 0; i < columns.length; i++) {
                    providedValuesMap.put(columns[i], rowValues[i]);
                }

                MyRow newRow = new MyRow(tableSchema, providedValuesMap, tableName);
                rowsToInsert.add(newRow);
            }
        } catch (IllegalArgumentException e) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.insertFailed() + " " + e.getMessage()));
        }


        int rowsInserted = targetTable.insert(rowsToInsert.toArray(new Row[0]));

        if (rowsInserted != rowsToInsert.size()) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), rowsInserted,
                    Optional.of(QueryResultMessages.insertFailed()));
        }

        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), rowsInserted, Optional.empty());
    }

    // Helper to get all fields referenced within a condition tree
    private Set<Field> getFieldsFromCondition(Condition condition) {
        if (condition == null) {
            return Collections.emptySet();
        }
        return condition.getAssociatedFields();
    }

    // Helper to extract only AggregateFields from a collection of Fields
    private List<AggregateField> getAggregateFields(Collection<Field> fields) {
        if (fields == null) {
            return Collections.emptyList();
        }
        return fields.stream()
                .filter(f -> f instanceof AggregateField)
                .map(f -> (AggregateField) f)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Fully implements SELECT execution including WHERE, GROUP BY, HAVING,
     * Aggregates, ORDER BY, LIMIT, OFFSET.
     *
     * @param query The MySelectQuery object containing all clause info.
     * @return MyQueryResult with processed rows.
     */
    private QueryResult selectFromTable(MySelectQuery query) {
        String tableName = query.getTableName();
        List<Field> selectFields = query.getSelectFields();
        boolean selectAll = query.isSelectAll();
        Condition whereCondition = query.getWhereCondition();
        List<Field> groupByFields = query.getGroupByFields();
        Condition havingCondition = query.getHavingCondition();
        List<OrderedField> orderByFields = query.getOrderByFields();
        Integer limit = query.getLimit();
        Integer offset = query.getOffset();


        // --- 1. FROM: Find Table ---
        MyTable targetTable = this.tables.stream()
                .filter(t -> t.getName().equals(tableName))
                .findFirst()
                .orElse(null);

        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }
        MyColumn[] tableSchema = targetTable.getColumns();

        // --- 2. WHERE: Filter Rows ---
        List<Row> filteredRows = new ArrayList<>();
        for (Row currentRow : targetTable.getRows()) {
            if (!(currentRow instanceof MyRow currentMyRow)) continue;
            boolean passesWhere = true;
            if (whereCondition != null) {
                passesWhere = Boolean.TRUE.equals(whereCondition.apply(currentMyRow));
            }
            if (passesWhere) {
                filteredRows.add(currentMyRow);
            }
        }

        List<Row> processedRows;

        // --- 3. GROUP BY / Aggregation ---
        boolean isGrouped = (groupByFields != null && !groupByFields.isEmpty());

        Set<Field> allReferencedFields = new HashSet<>(selectFields != null ? selectFields : Collections.emptyList());
        if (havingCondition != null) {
            allReferencedFields.addAll(getFieldsFromCondition(havingCondition));
        }

        List<AggregateField> allRequiredAggregates = getAggregateFields(allReferencedFields);

        if (isGrouped) {
            // --- Grouping ---
            Map<GroupKey, List<Row>> groups = groupRows(filteredRows, groupByFields);
            List<Row> aggregatedRows = new ArrayList<>();

            // --- Aggregation ---
            for (Map.Entry<GroupKey, List<Row>> entry : groups.entrySet()) {
                List<Row> groupRows = entry.getValue();
                List<MyValue> resultValuesForGroup = new ArrayList<>();

                for (int i = 0; i < groupByFields.size(); i++) {
                    Field groupField = groupByFields.get(i);
                    Object groupKeyValue = entry.getKey().keyParts().get(i);
                    MyColumn groupColDef = findColumnDef(tableSchema, groupField.getFieldName());
                    resultValuesForGroup.add(new MyValue(groupKeyValue, groupColDef));
                }

                // Calculate aggregates
                for (AggregateField aggField : allRequiredAggregates) {
                    MyValue aggResult = calculateAggregate(aggField, groupRows, tableSchema);
                    resultValuesForGroup.add(aggResult);
                }

                aggregatedRows.add(new MyRow(resultValuesForGroup, tableName));
            }
            processedRows = aggregatedRows;

        } else if (!allRequiredAggregates.isEmpty()) {
            List<MyValue> resultValuesForGroup = new ArrayList<>();
            for (AggregateField aggField : allRequiredAggregates) {
                MyValue aggResult = calculateAggregate(aggField, filteredRows, tableSchema);
                resultValuesForGroup.add(aggResult);
            }
            processedRows = List.of(new MyRow(resultValuesForGroup, tableName));

        } else {
            // --- No GROUP BY, No Aggregates ---
            processedRows = filteredRows;
        }

        // --- 4. HAVING: Filter Groups/Aggregated Rows ---
        List<Row> rowsAfterHaving = processedRows;
        if (havingCondition != null) {
            rowsAfterHaving = new ArrayList<>();
            for (Row groupRow : processedRows) {
                if (!(groupRow instanceof MyRow currentMyRow)) continue; // Skip non-MyRow
                if (Boolean.TRUE.equals(havingCondition.apply(currentMyRow))) {
                    rowsAfterHaving.add(currentMyRow);
                }
            }
        }


        // --- 5. ORDER BY ---  (Moved Before Projection)
        List<Row> sortedRows = getRows(rowsAfterHaving, orderByFields);

        // --- 6. SELECT Projection ---
        List<ResultRow> projectedRows = new ArrayList<>();
        List<Field> finalSelectFieldsList;

        if (selectAll) {
            finalSelectFieldsList = Arrays.stream(tableSchema)
                    .map(c -> Dsl.col(c.getName()))
                    .collect(Collectors.toList());
        } else {
            finalSelectFieldsList = selectFields;
        }

        for (Row sourceRow : sortedRows) {
            if (!(sourceRow instanceof MyRow sourceMyRow)) continue;

            List<MyValue> projectedValues = new ArrayList<>();
            assert finalSelectFieldsList != null;
            for (Field selectField : finalSelectFieldsList) {
                String fieldName = selectField.getFieldName();
                String alias = selectField.getAlias();
                String resultColumnName = (alias != null && !alias.isBlank()) ? alias : fieldName;

                Value valueToProject = sourceMyRow.getValue(resultColumnName);
                if (valueToProject == null && !resultColumnName.equals(fieldName)) {
                    valueToProject = sourceMyRow.getValue(fieldName);
                }


                if (valueToProject instanceof MyValue valueToProjectMyValue) {

                    MyType valueType = valueToProjectMyValue.getType();
                    MyColumn resultColDef = new MyColumn(resultColumnName, valueType.name());
                    projectedValues.add(new MyValue(valueToProjectMyValue.getValue(), resultColDef, fieldName));
                } else {
                    throw new IllegalArgumentException("Bad type: " + valueToProject);
                }
            }
            projectedRows.add(new MyRow(projectedValues, tableName));
        }


        // --- 7. LIMIT / OFFSET ---
        List<ResultRow> finalRows = projectedRows;
        int totalRowsAvailable = finalRows.size();
        int effectiveOffset = (offset != null && offset >= 0) ? offset : 0;
        int count = (limit != null && limit >= 0) ? limit : totalRowsAvailable;

        if (effectiveOffset >= totalRowsAvailable || count == 0) {
            finalRows = Collections.emptyList();
        } else {
            int endIndex = Math.min(effectiveOffset + count, totalRowsAvailable);
            if (effectiveOffset < endIndex) {
                finalRows = new ArrayList<>(projectedRows.subList(effectiveOffset, endIndex));
            } else {
                finalRows = Collections.emptyList();
            }
        }

        // --- 8. Return Final Result ---
        ResultRow[] finalPayload = finalRows.toArray(new ResultRow[0]);

        // --- 9. CSV Export ---
        String fileName = query.getFileName();
        if (fileName != null) {
            String delimiter = query.getDelimiter();
            String charsetName = query.getCharsetName();
            boolean withHeader = query.getWithHeader();

            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName),
                    Charset.forName(charsetName)))) {
                if (withHeader) {
                    String header = finalSelectFieldsList.stream()
                            .map(Field::getFieldName)
                            .collect(Collectors.joining(delimiter));
                    writer.write(header);
                    writer.write("\n");
                    //writer.newLine(); - it gave me an error while testing so I had to replace that tith \n
                }

                for (int i = 0; i < finalRows.size(); i++) {
                    ResultRow row = finalRows.get(i);
                    if (!(row instanceof MyRow myRow)) continue;
                    String line = Arrays.stream(myRow.getValues())
                            .map(val -> val == null || val.getValue() == null ? "" : val.getValue().toString())
                            .collect(Collectors.joining(delimiter));

                    writer.write(line);
                    if (i < finalRows.size() - 1) {
                        writer.write("\n");
                        //writer.write(System.lineSeparator()); - it gave me an error while testing
                        // so I had to replace that tith \n
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to export CSV: " + e.getMessage());
            }
        }


        return new MyQueryResult(QueryResultStatus.OK, Optional.of(Arrays.asList(finalPayload)), finalPayload.length, Optional.empty());
    }

    // Helper function for sortedRows
    private static List<Row> getRows(List<Row> rowsAfterHaving, List<OrderedField> orderByFields) {
        List<Row> sortedRows = rowsAfterHaving;
        if (orderByFields != null && !orderByFields.isEmpty()) {
            sortedRows = new ArrayList<>(rowsAfterHaving);
            Comparator<Row> comparator = (row1, row2) -> {
                if (!(row1 instanceof MyRow myRow1 && row2 instanceof MyRow myRow2)) {
                    System.err.println("Warning: Comparing non-MyRow objects during ORDER BY.");
                    return 0;
                }
                for (OrderedField field : orderByFields) {
                    String nameToCompare = (field.getAlias() != null && !field.getAlias().isBlank())
                            ? field.getAlias()
                            : field.getFieldName();


                    Value val1 = myRow1.getValue(nameToCompare);
                    Value val2 = myRow2.getValue(nameToCompare);

                    Integer comparisonResult = compareRowValues(val1, val2);

                    if (comparisonResult != null && comparisonResult != 0) {
                        boolean ascending = field.isAscending().orElse(true);
                        return ascending ? comparisonResult : -comparisonResult;
                    }
                }
                return 0;
            };

            sortedRows.sort(comparator);

        }
        return sortedRows;
    }


    // --- Helper for ORDER BY comparison ---
    private static Integer compareRowValues(Value v1, Value v2) {
        MyValue myV1 = (v1 instanceof MyValue) ? (MyValue) v1 : null;
        MyValue myV2 = (v2 instanceof MyValue) ? (MyValue) v2 : null;
        try {
            if (myV1 == null && myV2 == null) return 0;
            if (myV1 == null) return -1;
            if (myV2 == null) return 1;
            if (!myV1.getType().equals(myV2.getType())) return null;
            return myV1.compareTo(myV2);
        } catch (ClassCastException | NullPointerException e) {
            System.err.println("Comparison failed during ORDER BY: " + e.getMessage());
            return null;
        }
    }

    // --- Helper for finding Column Definition ---
    private MyColumn findColumnDef(MyColumn[] schema, String name) {
        return Arrays.stream(schema).filter(c -> c.getName().equals(name)).findFirst().orElse(null);
    }


    // --- Helper for GROUP BY Key ---
    private record GroupKey(List<Object> keyParts) {
    }

    private Map<GroupKey, List<Row>> groupRows(List<Row> rows, List<Field> groupByFields) {
        Map<GroupKey, List<Row>> groups = new HashMap<>();
        for (Row row : rows) {
            if (!(row instanceof MyRow myRow)) continue;
            List<Object> keyValues = new ArrayList<>();
            boolean validKey = true;
            for (Field groupField : groupByFields) {
                Value val = myRow.getValue(groupField.getFieldName());
                if (val == null) {
                    System.err.println("Error: Grouping column '" + groupField.getFieldName() + "' not found in row.");
                    validKey = false; break;
                }
                keyValues.add(val.getValue());
            }
            if (validKey) {
                GroupKey key = new GroupKey(keyValues);
                groups.computeIfAbsent(key, k -> new ArrayList<>()).add(myRow);
            }
        }
        return groups;
    }

    // --- Helper for Aggregation ---
    private MyValue calculateAggregate(AggregateField aggField, List<Row> groupRows, MyColumn[] tableSchema) {
        AggregateField.AggregateFunction function = aggField.getFunctionType();
        String targetColName = aggField.getTargetColumnName();
        String resultName = aggField.getAlias() != null ? aggField.getAlias() : aggField.getFieldName();

        if (function == AggregateField.AggregateFunction.COUNT && targetColName == null) {
            MyColumn resultCol = new MyColumn(resultName, "INTEGER");
            return new MyValue(groupRows.size(), resultCol);
        }

        MyColumn targetColDef = findColumnDef(tableSchema, targetColName);
        MyType targetType = targetColDef.getType();

        List<MyValue> nonNullValues = groupRows.stream()
                .map(row -> ((MyRow)row).getValue(targetColName))
                .filter(Objects::nonNull)
                .filter(myValue -> myValue.getValue() != null)
                .toList();

        switch (function) {
            case COUNT:
                MyColumn countCol = new MyColumn(resultName, "INTEGER");
                return new MyValue(nonNullValues.size(), countCol);

            case SUM:
                MyColumn sumCol = new MyColumn(resultName, targetType.name());
                if (targetType == MyType.INTEGER) {
                    int sum = nonNullValues.stream().mapToInt(v -> (Integer) v.getValue()).sum();
                    return new MyValue(sum, sumCol);
                } else if (targetType == MyType.REAL) {
                    double sum = nonNullValues.stream().mapToDouble(v -> (Double) v.getValue()).sum();
                    return new MyValue(sum, sumCol);
                } else {
                    System.err.println("Error: SUM cannot be applied to type " + targetType);
                    return new MyValue(null, sumCol);
                }

            case AVG:
                MyColumn avgCol = new MyColumn(resultName, "REAL");
                int count = nonNullValues.size();
                if (count == 0) return new MyValue(null, avgCol);

                if (targetType == MyType.INTEGER) {
                    double sum = nonNullValues.stream().mapToInt(v -> (Integer) v.getValue()).sum();
                    return new MyValue(sum / count, avgCol);
                } else if (targetType == MyType.REAL) {
                    double sum = nonNullValues.stream().mapToDouble(v -> (Double) v.getValue()).sum();
                    return new MyValue(sum / count, avgCol);
                } else {
                    System.err.println("Error: AVG cannot be applied to type " + targetType);
                    return new MyValue(null, avgCol);
                }

            case MIN:
            case MAX:
                MyColumn minMaxCol = new MyColumn(resultName, targetType.name());
                Optional<MyValue> resultOpt = nonNullValues.stream()
                        .min(function == AggregateField.AggregateFunction.MIN ? MyValue::compareTo : Collections.reverseOrder(MyValue::compareTo));
                return resultOpt.map(v -> new MyValue(v.getValue(), minMaxCol))
                        .orElse(new MyValue(null, minMaxCol));

            default:
                throw new IllegalStateException("Unsupported aggregate function: " + function);
        }
    }


    /**
     * Executes an ALTER TABLE operation (Rename, Add Column, Drop Column).
     * Modifies the table definition and potentially existing rows.
     * Assumes required methods exist in MyTable.
     */
    private QueryResult alterTable(MyAlterTableQuery query) {
        String tableName = query.getTableName();
        MyAlterTableQuery.AlterType alterType = query.getAlterType();

        MyTable targetTable = null;
        for (MyTable table : this.tables) {
            if (table.getName().equals(tableName)) {
                targetTable = table;
                break;
            }
        }

        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }

        try {
            return switch (alterType) {
                case RENAME_TABLE -> handleRenameTable(targetTable, query.getNewTableName());
                case ADD_COLUMN -> handleAddColumn(targetTable, query.getColumnsToAdd());
                case DROP_COLUMN -> handleDropColumn(targetTable, query.getColumnsToDrop());
            };
        } catch (Exception e) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.unsupportedQueryType("Unsupported alterType: " + alterType)));
        }
    }

    private QueryResult handleRenameTable(MyTable targetTable, String newTableName) {
        for (MyTable table : this.tables) {
            if (table.getName().equals(newTableName)) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.tableAlreadyExists(newTableName)));
            }
        }
        targetTable.setName(newTableName);
        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0, Optional.empty());
    }

    private QueryResult handleAddColumn(MyTable targetTable, Map<String, String> columnsToAdd) {
        List<MyColumn> addedColumnDefs = new ArrayList<>();

        for (Map.Entry<String, String> entry : columnsToAdd.entrySet()) {
            String colName = entry.getKey();
            String colTypeStr = entry.getValue();

            if (Arrays.stream(targetTable.getColumns()).anyMatch(c -> c.getName().equals(colName))) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of(QueryResultMessages.insertFailed()));
            }

            MyColumn newColumn = new MyColumn(colName, colTypeStr);
            if (newColumn.getType() == null) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of("Invalid type '" + colTypeStr + "' for column '" + colName + "'."));
            }

            targetTable.addColumn(newColumn);
            addedColumnDefs.add(newColumn);
        }

        List<Row> originalRows = targetTable.getRows();
        List<Row> newRowList = new ArrayList<>(originalRows.size());
        MyColumn[] finalColumns = targetTable.getColumns();

        for (Row currentRow : originalRows) {
            if (!(currentRow instanceof MyRow currentMyRow)) {
                System.err.println("Warning: Skipping non-MyRow object during ADD COLUMN in table " + targetTable.getName());
                newRowList.add(currentRow); continue;
            }

            List<MyValue> currentValues = Arrays.stream(currentMyRow.getValues())
                    .map(v -> (MyValue) v)
                    .collect(Collectors.toList());

            for (MyColumn addedCol : addedColumnDefs) {
                currentValues.add(new MyValue(null, addedCol));
            }

            Map<String, MyValue> valueMap = currentValues.stream()
                    .collect(Collectors.toMap(MyValue::getName, v -> v));
            List<MyValue> finalValuesInOrder = new ArrayList<>();
            for(MyColumn col : finalColumns) {
                finalValuesInOrder.add(valueMap.get(col.getName()));
            }

            MyRow newRow = new MyRow(finalValuesInOrder, targetTable.getName());
            newRowList.add(newRow);
        }

        targetTable.setRows(newRowList);

        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0, Optional.empty());
    }


    private QueryResult handleDropColumn(MyTable targetTable, List<String> columnsToDrop) {
        List<String> successfullyDropped = new ArrayList<>();
        String pkColumnName = targetTable.getPrimaryKeyColumnName();

        for (String colNameToDrop : columnsToDrop) {
            MyColumn columnToRemove = null;
            for(MyColumn col : targetTable.getColumns()){
                if(col.getName().equals(colNameToDrop)){
                    columnToRemove = col;
                    break;
                }
            }

            if (columnToRemove == null) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of("Column '" + colNameToDrop + "' not found in table '" + targetTable.getName() + "'."));
            }
            if (colNameToDrop.equals(pkColumnName)) {
                return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                        Optional.of("Cannot drop primary key column '" + colNameToDrop + "'."));
            }

            boolean removed = targetTable.dropColumnDefinition(colNameToDrop);
            if(removed) {
                successfullyDropped.add(colNameToDrop);
            } else {
                System.err.println("Failed to remove column definition for: " + colNameToDrop);
            }
        }


        List<Row> originalRows = targetTable.getRows();
        List<Row> newRowList = new ArrayList<>(originalRows.size());

        for (Row currentRow : originalRows) {
            if (!(currentRow instanceof MyRow currentMyRow)) {
                System.err.println("Warning: Skipping non-MyRow object during DROP COLUMN in table " + targetTable.getName());
                continue;
            }

            List<MyValue> remainingValues = new ArrayList<>();
            for (Value val : currentMyRow.getValues()) {
                if (!successfullyDropped.contains(val.getName())) {
                    remainingValues.add((MyValue) val);
                }
            }

            MyRow newRow = new MyRow(remainingValues, targetTable.getName());
            newRowList.add(newRow);
        }

        targetTable.setRows(newRowList);

        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0,
                Optional.empty());
    }

    /**
     * Executes an UPDATE operation on the specified table.
     *
     * @param targetTableField Field representing the table to update.
     * @param setAssignments Map of column Fields to new literal values.
     * @param whereCondition Optional condition to filter rows for update.
     * @return QueryResult indicating success (with rows affected) or error.
     */
    private QueryResult updateTable(Field targetTableField, Map<Field, Object> setAssignments, Condition whereCondition) {
        String tableName = targetTableField.getFieldName();

        MyTable targetTable = null;
        for (MyTable table : this.tables) {
            if (table.getName().equals(tableName)) {
                targetTable = table;
                break;
            }
        }

        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }

        Map<String, MyColumn> tableColumnsMap = Arrays.stream(targetTable.getColumns())
                .collect(Collectors.toMap(MyColumn::getName, col -> col));

        List<Row> originalRows = targetTable.getRows();
        List<Row> newRowList = new ArrayList<>(originalRows.size());
        int updatedRowCount = 0;

        for (Row currentRow : originalRows) {

            if (!(currentRow instanceof MyRow currentMyRow)) {
                System.err.println("Warning: Encountered non-MyRow object in MyTable row list for table " + tableName);
                newRowList.add(currentRow);
                continue;
            }

            boolean matches = true;
            if (whereCondition != null) {
                Boolean applyResult = whereCondition.apply(currentMyRow);
                matches = Boolean.TRUE.equals(applyResult);
            }

            if (matches) {
                updatedRowCount++;
                Map<String, Value> currentValuesMap = new HashMap<>();
                for (Value val : currentMyRow.getValues()) {
                    currentValuesMap.put(val.getName(), val);
                }

                for (Map.Entry<Field, Object> assignment : setAssignments.entrySet()) {
                    Field columnField = assignment.getKey();
                    Object literalValue = assignment.getValue();
                    String colName = columnField.getFieldName();

                    MyColumn targetColumn = tableColumnsMap.get(colName);
                    if (targetColumn == null) {
                        return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                                Optional.of(QueryResultMessages.insertFailed()));
                    }

                    MyValue newValue = new MyValue(literalValue, targetColumn);
                    currentValuesMap.put(colName, newValue);
                }

                List<MyValue> updatedValuesInOrder = new ArrayList<>();
                for (MyColumn col : targetTable.getColumns()) {
                    updatedValuesInOrder.add((MyValue) currentValuesMap.get(col.getName()));
                }

                MyRow updatedRow = new MyRow(updatedValuesInOrder, tableName);
                newRowList.add(updatedRow);

            } else {
                newRowList.add(currentRow);
            }
        }

        targetTable.setRows(newRowList);
        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), updatedRowCount, Optional.empty());
    }
    /**
     * Executes a DELETE operation on the specified table.
     * Removes rows matching the WHERE condition, or all rows if no condition is given.
     *
     * @param targetTableField Field representing the table to delete from.
     * @param whereCondition Optional condition to filter rows for deletion (can be null).
     * @return QueryResult indicating success (with rows affected/deleted) or error.
     */
    private QueryResult deleteFromTable(Field targetTableField, Condition whereCondition) {
        String tableName = targetTableField.getFieldName();

        MyTable targetTable = null;
        for (MyTable table : this.tables) {
            if (table.getName().equals(tableName)) {
                targetTable = table;
                break;
            }
        }

        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }

        List<Row> originalRows = targetTable.getRows();
        List<Row> remainingRows = new ArrayList<>();
        int deletedRowCount = 0;

        for (Row currentRow : originalRows) {
            boolean deleteThisRow = false;

            if (whereCondition == null) {
                deleteThisRow = true;
            } else {
                if (!(currentRow instanceof MyRow currentMyRow)) {
                    System.err.println("Warning: Skipping non-MyRow object during DELETE in table " + tableName);
                } else {
                    Boolean conditionResult = whereCondition.apply(currentMyRow);
                    deleteThisRow = Boolean.TRUE.equals(conditionResult);
                }
            }

            if (deleteThisRow) {
                deletedRowCount++;
            } else {
                remainingRows.add(currentRow);
            }
        }

        if (deletedRowCount > 0) {
            targetTable.setRows(remainingRows);
        }

        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), deletedRowCount, Optional.empty());
    }

    /**
     * Stores the definition of an index. Does not build a queryable structure.
     */
    private QueryResult createIndex(String indexName, String tableName, OrderedField indexedColumn) {
        if (indexes.containsKey(indexName)) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of("Index with name '" + indexName + "' already exists."));
        }

        MyTable targetTable = null;
        for (MyTable table : this.tables) {
            if (table.getName().equals(tableName)) {
                targetTable = table;
                break;
            }
        }
        if (targetTable == null) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of(QueryResultMessages.tableNotFound(tableName)));
        }

        String columnName = indexedColumn.getFieldName();
        boolean columnExists = false;
        for (MyColumn col : targetTable.getColumns()) {
            if (col.getName().equals(columnName)) {
                columnExists = true;
                break;
            }
        }
        if (!columnExists) {
            return new MyQueryResult(QueryResultStatus.ERROR, Optional.empty(), 0,
                    Optional.of("Column '" + columnName + "' not found in table '" + tableName + "' for CREATE INDEX."));
        }

        IndexDefinition definition = new IndexDefinition(indexName, tableName, columnName, indexedColumn.isAscending());
        indexes.put(indexName, definition);

        return new MyQueryResult(QueryResultStatus.OK, Optional.empty(), 0, Optional.empty());
    }

    private record IndexDefinition(String indexName, String tableName, String columnName, Optional<Boolean> isAscending) {}

}
