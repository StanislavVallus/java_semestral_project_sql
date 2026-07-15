package cz.fi.muni.pb162.sqlike.query.result;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * @author Stanislav Vallus
 */

public record MyQueryResult(Status status, Optional<Iterable<ResultRow>> payload, int rowsAffected, Optional<String> errorMessage) implements QueryResult{
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof QueryResult other)) return false;

        if (!Objects.equals(this.status(), other.status())) return false;

        Optional<Iterable<ResultRow>> thisPayloadOpt = this.payload();
        Optional<Iterable<ResultRow>> otherPayloadOpt = other.payload();

        if (thisPayloadOpt.isPresent() != otherPayloadOpt.isPresent()) {
            return false;
        }

        if (thisPayloadOpt.isPresent()) {
            List<ResultRow> thisList = StreamSupport.stream(thisPayloadOpt.get().spliterator(), false).toList();
            List<ResultRow> otherList = StreamSupport.stream(otherPayloadOpt.get().spliterator(), false).toList();
            return Objects.equals(thisList, otherList);
        }
        return true;

    }

    /**
     * Calculates the hash code based on status and payload content,
     * as defined by the QueryResult interface.
     * Ignores rowsAffected and errorMessage.
     */
    @Override
    public int hashCode() {
        List<ResultRow> payloadList = payload.map(iterable ->
                StreamSupport.stream(iterable.spliterator(), false).toList()
        ).orElse(Collections.emptyList());

        return Objects.hash(status(), payloadList);
    }

    /**
     * Returns the string representation based on the payload content,
     * as defined by the QueryResult interface (rows separated by newlines).
     */
    @Override
    public String toString() {
        Optional<Iterable<ResultRow>> payloadOpt = this.payload();
        return payloadOpt.map(resultRows -> StreamSupport.stream(resultRows.spliterator(), false)
                .map(ResultRow::toString)
                .collect(Collectors.joining(System.lineSeparator()))).orElse("");
    }
}
