package org.blackhuhu.commandsystem.util.data_object;

import org.blackhuhu.commandsystem.api.data.DataType;

/** 内置类型的稳定协议键。容器与空值由对象协议直接处理。 */
public final class DataTypes {
    private DataTypes() {}

    public static final DataType NULL = new DataType("commandsystem:null", 1);
    public static final DataType OBJECT = new DataType("commandsystem:object", 1);
    public static final DataType LIST = new DataType("commandsystem:list", 1);
    public static final DataType STRING = new DataType("commandsystem:string", 1);
    public static final DataType BOOLEAN = new DataType("commandsystem:boolean", 1);
    public static final DataType LONG = new DataType("commandsystem:long", 1);
    public static final DataType DOUBLE = new DataType("commandsystem:double", 1);
    public static final DataType BYTES = new DataType("commandsystem:bytes", 1);
    public static final DataType UUID = new DataType("commandsystem:uuid", 1);

    public static boolean structural(DataType type) {
        return NULL.equals(type) || OBJECT.equals(type) || LIST.equals(type);
    }
}
