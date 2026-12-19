package com.moyuarcade.app.common;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.postgresql.util.PGobject;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 兼容 PostgreSQL JSONB 与 H2 VARCHAR/JSON 字段的通用 TypeHandler。
 */
public class JsonbStringTypeHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
            throws SQLException {
        String url = "";
        try {
            if (ps.getConnection() != null && ps.getConnection().getMetaData() != null) {
                url = ps.getConnection().getMetaData().getURL();
            }
        } catch (SQLException ignored) {
            // fallback to plain string
        }
        if (url != null && url.startsWith("jdbc:postgresql:")) {
            PGobject pgObject = new PGobject();
            pgObject.setType("jsonb");
            pgObject.setValue(parameter);
            ps.setObject(i, pgObject);
        } else {
            ps.setString(i, parameter);
        }
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return unwrap(rs.getObject(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return unwrap(rs.getObject(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return unwrap(cs.getObject(columnIndex));
    }

    private String unwrap(Object val) {
        if (val == null) return null;
        if (val instanceof PGobject pgObject) return pgObject.getValue();
        return val.toString();
    }
}
