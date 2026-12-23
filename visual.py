import subprocess as sp,time,re,xml.etree.ElementTree as ET
def adb(*args):
 return sp.check_output(['adb',*map(str,args)])
def shell(*args):return adb('shell',*args)
def shot(name,delay=1):
 time.sleep(delay)
 open('shots/'+name+'.png','wb').write(adb('exec-out','screencap','-p'))
def locate(name):
 shell('uiautomator','dump','/sdcard/ui.xml')
 root=ET.fromstring(adb('exec-out','cat','/sdcard/ui.xml'))
 for node in root.iter('node'):
  if name in (node.get('text'),node.get('content-desc')):
   x,y,r,b=map(int,re.findall(r'\d+',node.get('bounds')))
   return ((x+r)//2,(y+b)//2)
 print(name,[(n.get('text'),n.get('content-desc')) for n in root.iter('node') if n.get('text') or n.get('content-desc')])
 raise ValueError(name)
def tap(name):
 xy=locate(name)
 shell('input','tap',*xy)
 time.sleep(1)
 return xy
def drag(start,end,name):
 p=sp.Popen(['adb','shell','input','swipe',*map(str,(*start,*end,1800))])
 shot(name,.9)
 p.wait()
def launch(pkg):
 shell('am','start','-W','-n',pkg+'/.MainActivity')
 time.sleep(3)
shell('wm','size','720x1600')
shell('wm','density','320')
shell('cmd','uimode','night','yes')
adb('install','-r','app/build/outputs/apk/debug/app-debug.apk')
try:
 launch('com.xflasher.app')
 shot('home',4)
 for attempt in range(3):
  shell('input','tap',595,1410)
  shot('about'+str(attempt),2)
  try:
   locate('Settings')
   break
  except ValueError:
   if attempt == 2: raise
 tap('Settings')
 time.sleep(2)
 shot('settings')
 shell('input','swipe',320,1240,320,350,600)
 shot('footer',3)
 shell('input','tap',600,1425)
 shot('return',3)
 locate('About XFLasher')
 tap('Settings')
 time.sleep(2)
 x,y=locate('Liquid Glass')
 shell('input','tap',610,365)
 time.sleep(1)
 shell('input','swipe',320,1240,320,350,600)
 shot('solidFooter',3)
 shell('input','tap',600,1425)
 shot('solidReturn',3)
 locate('About XFLasher')
finally:
 open('shots/crash.txt','wb').write(adb('logcat','-d','-b','crash'))
