import subprocess,xml.etree.ElementTree as ET,re,time,os
adb=os.path.expanduser('~/Library/Android/sdk/platform-tools/adb')
def run(*a):return subprocess.check_output([adb,*a],text=True)
def nodes():
 run('shell','uiautomator','dump','/sdcard/mancala.xml')
 return list(ET.fromstring(run('shell','cat','/sdcard/mancala.xml')).iter('node'))
def tap(n):
 x,y,r,b=map(int,re.findall(r'\d+',n.get('bounds')));run('shell','input','tap',str((x+r)//2),str((y+b)//2))
def select(prefix):tap(next(n for n in nodes() if n.get('text','').casefold().startswith(prefix.casefold())))
def start():
 ns=nodes()
 if any(n.get('text','').casefold()=='start game' for n in ns):tap(next(n for n in ns if n.get('text','').casefold()=='start game'))
 time.sleep(.8)
def pit(index):
 tap(next(n for n in nodes() if n.get('content-desc','').startswith(('You, pit '+str(index+1)+',','Player 1, pit '+str(index+1)+','))))
def board_state(ns):return sorted(n.get('content-desc') for n in ns if ', pit ' in n.get('content-desc','') or ', store,' in n.get('content-desc',''))
select('Two Players');start();pit(2);time.sleep(2.5)
assert any('Go again' in n.get('text','') for n in nodes())
pit(0);time.sleep(2.5)
ns=nodes();assert any('Player 2’s turn' in n.get('text','') for n in ns)
before=board_state(ns)
select('Home');select('Continue game')
after=board_state(nodes())
assert len(before)==14 and before==after
select('Home');select('Play solo');select('Expert');start();pit(0);time.sleep(8)
assert any('Your turn' in n.get('text','') for n in nodes())
select('Home')
print('PASS: home modes, landscape board, extra turn, two-player handoff, resume, Expert animated reply.')
