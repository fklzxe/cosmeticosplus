# Genera texturas en ESCALA DE GRISES (luminancia). En el juego se recolorean:
# luminancia 0 -> Color 1 (el "negro"), luminancia 1 -> Color 2 (el "blanco").
import math, os
from PIL import Image
R=os.path.join(os.path.dirname(os.path.abspath(__file__)),"src/main/resources/assets/cosmeticosplus/textures")
def clamp(x): return max(0.0,min(1.0,x))
def hsh(x,y):
    n=(x*374761393+y*668265263)&0xffffffff; n=((n^(n>>13))*1274126177)&0xffffffff; return ((n^(n>>16))&0xffff)/65535.0
def g(l): v=int(clamp(l)*255); return (v,v,v,255)

# ---- Alas: 3 tonos (P=0, M=1, S=2), cada uno un bloque de 6 filas ----
im=Image.new("RGBA",(64,32),(0,0,0,0)); p=im.load()
base=[(0.03,0.07),(0.45,0.10),(0.88,0.12)]
for t,(b,a) in enumerate(base):
    for y in range(6):
        for x in range(64): p[x,t*6+y]=g(b+a*hsh(x,y+t*6))
os.makedirs(R+"/wings",exist_ok=True); im.save(R+"/wings/wing_tones.png")

# ---- Capas: 6 estilos x 8 fotogramas ----
def galaxia(px,py,f):
    l=0.06+0.22*py/15.0+0.10*clamp(math.sin((px+py)*0.55+f*2*math.pi/8))
    if hsh(px,py)>0.90:
        l=0.55+0.45*(0.5+0.5*math.sin(f*2*math.pi/8+hsh(py,px)*6.28))
    return l
def fuego(px,py,f):
    y=(py+f*2)%16
    n=hsh(px,y)*0.5+hsh(px//2,y//2+3)*0.5
    return clamp((py/15.0)*0.9+n*0.55-0.25+0.12*math.sin(px*1.3+f*2*math.pi/8))
def ondas(px,py,f):
    return 0.5+0.5*math.sin(px*0.7+py*0.45+f*2*math.pi/8)
def agua(px,py,f):
    a=f*2*math.pi/8
    v=0.35+0.22*math.sin(px*0.9+a)+0.22*math.sin(py*0.6-a)
    return 1.0 if v>0.74 else v
def nieve(px,py,f):
    l=0.12+0.13*py/15.0
    for k in range(7):
        bx=int(hsh(k,1)*10); y0=int(hsh(k,2)*16)
        sway=round(math.sin(f*2*math.pi/8+k))
        if (bx+sway)%10==px and (y0+f*2)%16==py: l=1.0
        if k%2==0 and (bx+sway+3)%10==px and (y0*3+f*2+5)%16==py: l=0.65
    return l
def rayo(px,py,f):
    flash=f in(1,2,5)
    l=0.05+0.03*py/15.0+(0.22 if flash else 0.0)
    if flash:
        x=2+int(hsh(f,9)*6)
        for y in range(16):
            x+=int(hsh(f,y)*3)-1; x=max(1,min(8,x))
            if y==py:
                if px==x: l=1.0
                elif abs(px-x)==1: l=max(l,0.55)
    return l
FN=[galaxia,fuego,ondas,agua,nieve,rayo]
os.makedirs(R+"/capes",exist_ok=True)
for si,fn in enumerate(FN):
    for f in range(8):
        im=Image.new("RGBA",(64,32),(0,0,0,0)); p=im.load()
        for ox in(1,12):
            for py in range(16):
                for px in range(10): p[ox+px,1+py]=g(fn(px,py,f))
        for x in range(22): p[x,0]=g(0); p[x,17]=g(0)
        for y in range(18): p[0,y]=g(0); p[11,y]=g(0)
        im.save(f"{R}/capes/cape_{si}_{f}.png")
