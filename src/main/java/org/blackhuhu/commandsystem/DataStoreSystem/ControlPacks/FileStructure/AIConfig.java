package org.blackhuhu.commandsystem.DataStoreSystem.ControlPacks.FileStructure;

public record AIConfig(
        String team,
        String requestList,
        Long defaultMoney
) {
    public static AIConfig empty() {
        return new AIConfig("empty_team","default",2000L);
    }
    public String getTeam(){
        return team;
    }
}
