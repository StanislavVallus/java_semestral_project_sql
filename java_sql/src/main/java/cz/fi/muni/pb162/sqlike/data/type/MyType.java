package cz.fi.muni.pb162.sqlike.data.type;

/**
 * Provides 3 data Types supported in this iteration of project
 *
 * @author Stanislav Vallus
 */
public enum MyType implements DataType {
    INTEGER,
    TEXT,
    REAL;

    @Override
    public String getSignature() {
        return this.toString();
    }
}
