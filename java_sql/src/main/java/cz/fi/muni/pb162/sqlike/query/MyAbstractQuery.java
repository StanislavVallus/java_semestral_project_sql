package cz.fi.muni.pb162.sqlike.query;

/**
 * Abstract class for overriding equals and hashCode method for qurries
 *
 * @author Stanislav Vallus
 */
public abstract class MyAbstractQuery implements Query{
    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != getClass()) {
            return false;
        }
        MyAbstractQuery query = (MyAbstractQuery) obj;
        return (this.toSqlString().equals(query.toSqlString()));
    }

    @Override
    public int hashCode() {
        return toSqlString().hashCode();
    }
}
