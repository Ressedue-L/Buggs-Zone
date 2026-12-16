-- Buggs Zone | Server-owned Creator seed for Project A-Life 1.5.6
-- Each entry defines a group, its encounter types and two original residents.
local roster = {
 {"loners","Loners","Independent guides who trade dry socks, maps and news from the cordon.","neutral",0.075,"roamer|scavenger_crew","patrol","Hat_WoolyHat","Jacket_LeatherBrown","Trousers_Denim","american_survivor_1","american_survivor_2","Moss","Turnpike"},
 {"bandits","Bandits","A loose toll gang that moves between rail yards and abandoned garages.","hostile",0.055,"roamer|outpost","guard","Hat_BandanaTied","Jacket_LeatherBlack","Trousers_Denim_Punk","outlaw_1","outlaw_2","Dice","Crowbar"},
 {"duty","Duty","Red Ledger volunteers keep an exclusion perimeter and record every breach.","careful",0.04,"patrol|outpost","patrol","Hat_Beret","Jacket_LeatherBlack","Trousers_CamoUrban","military_1","law_enforcement_operator_1","Ledger","Lockgate"},
 {"freedom","Freedom","Free Range scouts protect open trails and shelter independent travellers.","neutral",0.04,"patrol|scavenger_crew","patrol","Hat_BonnieHat_CamoGreen","Jacket_ArmyCamoGreen","Trousers_CamoGreen","american_survivor_3","american_survivor_1","Juniper","Freewheel"},
 {"ecologists","Ecologists","Field researchers label strange samples and chart emission shelters.","allied",0.025,"roamer|outpost","guard","Hat_HardHat","Jacket_WhiteTINT","Trousers_Denim","ecolog_1","ecolog_1","Dr Rowan","Dr Finch"},
 {"clearsky","Clear Sky","Wetland observers follow the storm front and share readings by radio.","neutral",0.025,"roamer|patrol","patrol","Hat_BaseballCap","Jacket_ArmyCamoUrban","Trousers_Denim","csky_1","csky_1","Bluejay","Marsh"},
 {"military","Military","A cordon detachment keeps watch at road crossings, wary of trespassers.","careful",0.04,"blockade|patrol","patrol","Hat_Army","Jacket_ArmyOliveDrab","Trousers_CamoGreen","military_1","military_2","Warden","Miller"},
 {"mercs","Mercenaries","Contract couriers in urban grey retrieve lost cases for unnamed clients.","careful",0.03,"patrol|roamer","patrol","Hat_BeretArmy","Jacket_ArmyCamoUrban","Trousers_CamoUrban","law_enforcement_operator_2","military_2","Slate","Courier"},
 {"monolith","Monolith","Isolated believers guard silent relay towers and shun the outside world.","hostile",0.015,"outpost|patrol","guard","Hat_ArmyDesert","Jacket_ArmyCamoDesert","Trousers_CamoUrban","outlaw_3","military_1","Chime","Vesper"}
}
local function append(old,extra)
    if old=="" then return extra end
    return old.."\n\n"..extra
end
local function install()
    if isClient() or not isServer() then return end
    local a=ProjectALife
    if not a or not a.CustomProfileAuthority or not a.CustomFactionAuthority then
        print("[BuggsZone] Creator not ready. No changes.") return
    end
    local pa,fa=a.CustomProfileAuthority,a.CustomFactionAuthority
    local ps,fs=pa.current(),fa.current()
    if not ps or not fs then print("[BuggsZone] No Creator store. No changes.") return end
    local p0,f0=pa.textOf(ps),fa.textOf(fs)
    if type(p0)~="string" or type(f0)~="string" then return end
    if string.find(p0,"buggszone_",1,true) or string.find(f0,"buggszone_",1,true) then
        print("[BuggsZone] Existing Creator entries preserved.") return
    end
    local factions,profiles,byKey={},{},{}
    for _,r in ipairs(roster) do
        local f=a.CustomFactions.blank("buggszone_"..r[1])
        f.general.name,f.general.description=r[2],r[3]
        f.general.category="Knox Exclusion Zone"
        f.spawn.enabled,f.spawn.natural=true,true
        f.spawn.peaceable=r[4]~="hostile"
        f.spawn.odds,f.spawn.encounterPool=r[5],r[6]
        f.spawn.program,f.spawn.programPool=r[7],r[7]
        f.spawn.fewest,f.spawn.most=1,2
        f.spawn.partyGroupMin,f.spawn.partyGroupMax=2,2
        f.spawn.firstDay,f.spawn.lastDay=0,3650
        f.spawn.includeWilderness=true
        f.relations.player=r[4]
        f.relations.unknown=r[1]=="monolith" and "hostile" or "neutral"
        byKey[r[1]]=f
        factions[#factions+1]=f
        for i=1,2 do
            local p=a.CustomProfiles.blank(f.id.."_"..tostring(i))
            p.general.name,p.general.faction=r[12+i],f.id
            p.general.notes=r[3]
            p.general.voiceProfile="pal_"..r[10+i]
            p.general.defaultActivity=r[7]
            for _,set in ipairs({p.clothing,p.outfits.A}) do
                set.Hat="Base."..r[8]
                set.Jacket="Base."..r[9]
                set.Pants="Base."..r[10]
                set.Shoes=i==1 and "Base.Shoes_BlackBoots" or "Base.Shoes_ArmyBoots"
            end
            profiles[#profiles+1]=p
        end
    end
    local function connect(x,y,word)
        local b,c=byKey[x],byKey[y]
        b.relations[c.id]=word
        c.relations[b.id]=word
    end
    for _,r in ipairs(roster) do
        if r[1]~="monolith" then connect("monolith",r[1],"hostile") end
    end
    for _,key in ipairs({"loners","duty","military","clearsky","ecologists"}) do connect("bandits",key,"hostile") end
    connect("freedom","duty","hostile")
    connect("freedom","military","hostile")
    connect("duty","military","allied")
    connect("clearsky","ecologists","allied")
    connect("loners","ecologists","allied")
    connect("mercs","military","careful")
    connect("mercs","loners","careful")
    local newP=append(p0,a.CustomProfiles.serializeProfiles(profiles))
    local newF=append(f0,a.CustomFactions.serializeFactions(factions))
    local ok,reason=pa.replaceCreator(newP,newF)
    if ok then print("[BuggsZone] Installed 9 factions and 18 profiles.")
    else print("[BuggsZone] Creator rejected import: "..tostring(reason)) end
end
local function boot()
    local ok,reason=pcall(install)
    if not ok then print("[BuggsZone] Import stopped: "..tostring(reason)) end
end
if Events and Events.OnServerStarted then Events.OnServerStarted.Add(boot) end

