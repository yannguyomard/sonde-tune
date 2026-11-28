import math, sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter
root = sys.argv[1]
BG=(5,7,11); ACC=(63,240,207); TXT=(233,238,246); MUT=(137,148,168)

def logo(d, cx, cy, s, ss):
    # s = taille d'une unite du dessin d'origine (repere 28x28 centre sur 14,14)
    def P(x, y): return (cx + (x-14)*s, cy + (y-14)*s)
    w = max(1, round(1.6*s))
    for r, a in ((6.4, 255), (11, 140)):
        t=a/255; col = tuple(round(BG[i]+(ACC[i]-BG[i])*t) for i in range(3)) + (255,)
        for start in (180-45, -45):
            x0,y0 = P(14-r,14-r); x1,y1 = P(14+r,14+r)
            x0-=w/2; y0-=w/2; x1+=w/2; y1+=w/2   # PIL trace l'epaisseur vers l'interieur
            d.arc([x0,y0,x1,y1], start, start+90, fill=col, width=w)
            for ang in (start, start+90):   # bouts arrondis
                px,py = P(14+r*math.cos(math.radians(ang)), 14+r*math.sin(math.radians(ang)))
                d.ellipse([px-w/2,py-w/2,px+w/2,py+w/2], fill=col)
    x0,y0 = P(11.4,11.4); x1,y1 = P(16.6,16.6); d.ellipse([x0,y0,x1,y1], fill=ACC+(255,))
    w2 = max(1, round(1.4*s)); a=P(14,10.2); b=P(14,1.5)
    d.line([a,b], fill=TXT+(255,), width=w2)
    for p in (a,b): d.ellipse([p[0]-w2/2,p[1]-w2/2,p[0]+w2/2,p[1]+w2/2], fill=TXT+(255,))

def glow(size, cx, cy, rad, col, alpha):
    g = Image.new('RGBA', size, (0,0,0,0)); gd = ImageDraw.Draw(g)
    gd.ellipse([cx-rad,cy-rad,cx+rad,cy+rad], fill=col+(alpha,))
    return g.filter(ImageFilter.GaussianBlur(rad*0.45))

SS=4
# icone 512 (pleine surface : Google applique son propre masque)
N=512*SS; im=Image.new('RGBA',(N,N),BG+(255,))
im.alpha_composite(glow((N,N), N/2, N*0.52, N*0.30, ACC, 40))
d=ImageDraw.Draw(im); logo(d, N/2, N*0.53, N/40, SS)
im.resize((512,512), Image.LANCZOS).convert('RGB').save(f'{root}/store/icone-512.png')

# image de presentation 1024x500
W,H=1024*SS,500*SS; im=Image.new('RGBA',(W,H),BG+(255,))
im.alpha_composite(glow((W,H), W*0.22, H*0.5, H*0.42, ACC, 38))
im.alpha_composite(glow((W,H), W*0.85, H*0.1, H*0.35, (255,111,184), 18))
d=ImageDraw.Draw(im)
for r in (0.20,0.32,0.44):   # anneaux sonar
    R=H*r; d.ellipse([W*0.22-R,H*0.5-R,W*0.22+R,H*0.5+R], outline=(26,31,40,255), width=SS*2)
logo(d, W*0.22, H*0.5, H*0.0105, SS)
f=ImageFont.truetype(f'{root}/app/src/main/assets/fonts/SpaceGrotesk.ttf', 112*SS); f.set_variation_by_axes([600])
f=ImageFont.truetype(f'{root}/app/src/main/assets/fonts/SpaceGrotesk.ttf', 86*SS); f.set_variation_by_axes([600])
x=W*0.43; y0=H*0.30
d.text((x,y0),"SOND",font=f,fill=TXT); tw=d.textlength("SOND",font=f)
d.text((x+tw,y0),"e",font=f,fill=ACC); tw+=d.textlength("e",font=f)
d.text((x+tw,y0)," Tune",font=f,fill=TXT)
m=ImageFont.truetype(f'{root}/app/src/main/assets/fonts/SpaceGrotesk.ttf', 34*SS); m.set_variation_by_axes([450])
d.text((x+4*SS,H*0.58),"Accordeur gratuit, précis au cent",font=m,fill=TXT)
k=ImageFont.truetype(f'{root}/app/src/main/assets/fonts/JetBrainsMono.ttf', 22*SS); k.set_variation_by_axes([420])
tag="67 ACCORDAGES · GUITARE · BASSE · UKULÉLÉ · VIOLON"
sz=17
while d.textlength(tag,font=k) > W-x-60*SS:
    sz-=1; k=ImageFont.truetype(f'{root}/app/src/main/assets/fonts/JetBrainsMono.ttf', sz*SS); k.set_variation_by_axes([420])
d.text((x+4*SS,H*0.70),tag,font=k,fill=MUT)
im.resize((1024,500), Image.LANCZOS).convert('RGB').save(f'{root}/store/presentation-1024x500.png')
