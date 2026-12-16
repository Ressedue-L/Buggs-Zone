from pathlib import Path
from lupa.lua51 import LuaRuntime
import sys,re
al,zone,voices,game=map(Path,sys.argv[1:5])
L=LuaRuntime(unpack_returned_tuples=True)
def read(name):
 p=next(al.rglob(name.split('/')[-1]+'.lua'))
 return p.read_text(encoding='utf-8-sig')
L.globals().read_module=read
L.execute("""ProjectALife={}; Events={OnServerStarted={Add=function(fn) boot=fn end}}
function isServer() return true end
function isClient() return false end
local seen={}
function require(name)
 if seen[name] then return end
 seen[name]=true
 assert(loadstring(read_module(name),name))()
end
require('ALifeCustomFactions')
require('ALifeCustomProfiles')
require('ALifeCustomFactionAuthority')
require('ALifeCustomProfileAuthority')
local A=ProjectALife
local ps,fs={text=""},{text=""}
A.CustomFactionAuthority.current=function()return fs end
A.CustomProfileAuthority.current=function()return ps end
commits=0
A.CustomProfileAuthority.replaceCreator=function(p,f)
 local pr,err=A.CustomProfiles.validate(p,nil,true)
 assert(pr,err)
 local fr,err=A.CustomFactionAuthority.validate(f)
 assert(fr,err)
 assert(#fr==9 and #pr==18)
 for i,x in ipairs(pr)do assert(x.general.faction==fr[math.ceil(i/2)].id) end
 ps.text=p; fs.text=f; commits=commits+1
 return true
end
""")
src=zone.read_text()
L.execute(src)
L.execute("boot();boot();assert(commits==1)")
voices=next(voices.rglob("ZZ_ProjectALifeTeamVoices.lua")).read_text(encoding='utf-8-sig')
scripts='\n'.join(p.read_text(errors='ignore') for p in (game/'media/scripts').rglob('*.txt'))
for item in re.findall(r'"((?:Hat|Trousers|Jacket)_\w+)"',src)+['Shoes_BlackBoots','Shoes_ArmyBoots']:
 assert re.search(r'\bitem\s+'+item+r'\b',scripts),item
for v in re.findall(r'"([a-z_]+_[123])"',src):
 assert 'pal_'+v in voices,v
print('Validated Creator records, clothing, voice IDs and repeat launch')

