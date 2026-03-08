package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks;

//游戏文件的存储的结构，用于快速找到对应文件的索引
public enum FilePath {
    /*
    最外层存放在command_system下的文件，这些文件的作用是进行通用数据装载
     */
    Builtin("builtin"),
    Cache("cache"),
    Custom("custom"),
    KeyWords("key_words"),
    CustomGuiSetting("custom_gui_setting"),
    BlackList("black.text"),

    /*
    客户端的文件
     */
    Lang("lang"),
    GuiLoading("base_rules_index/gui_loading.json"),

    /*
    服务端的文件
     */

    Auth("base_rules_index/auth.json"),
    AIConfig("base_rules_index/ai_config.json"),
    Members("base_rules_index/members.json"),
    ResourceToMoney("base_rules_index/resource_to_money.json"),
    TechTree("base_rules_index/tech_tree.json")
   ;

    //final Path configDir = FMLPaths.CONFIGDIR.get();
    private final String path;

    FilePath(String path) {
        this.path = path;
    }

    public String get() {
        return path;
    }

    @Override
    public String toString() {
        return path;
    }
}
