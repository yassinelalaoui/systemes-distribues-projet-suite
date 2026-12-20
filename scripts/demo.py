"""Run in order: setup, decide (notification stopped), verify, replay, verify."""
import argparse
import json
import subprocess
import urllib.request
import urllib.parse
import urllib.error
import os
from pathlib import Path

parser=argparse.ArgumentParser()
parser.add_argument('phase',choices=['setup','decide','verify','replay'])
parser.add_argument('--state',default='../scenario-state.json')
args=parser.parse_args()
state=Path(args.state)
gateway='http://localhost:9999'
secret='local-demo-change-me'

def request(url,method='GET',body=None,token=None,expected=200,form=False,headers=None):
    h=dict(headers or {})
    if token: h['Authorization']='Bearer '+token
    data=None
    if body is not None:
        data=(urllib.parse.urlencode(body) if form else json.dumps(body)).encode()
        h['Content-Type']='application/x-www-form-urlencoded' if form else 'application/json'
    try:
        with urllib.request.urlopen(urllib.request.Request(url,data=data,headers=h,method=method),timeout=120) as r:
            status=r.status; raw=r.read().decode()
    except urllib.error.HTTPError as e:
        status=e.code; raw=e.read().decode()
    if status not in (expected if isinstance(expected,tuple) else (expected,)):
        raise RuntimeError(f'{method} {url}: HTTP {status}, attendu {expected}')
    try: return json.loads(raw)
    except json.JSONDecodeError: return raw

def token(user,password):
    return request(os.environ.get('KEYCLOAK_BASE','http://localhost:8080')+'/realms/glsid/protocol/openid-connect/token','POST',
      {'grant_type':'password','client_id':'credit-angular','username':user,'password':password},form=True)['access_token']

client=token('client1','client-demo')
other=token('client2','client-demo')
advisor=token('conseiller','advisor-demo')
api=gateway+'/credit-service/api'
def bot(text):
    return request('http://localhost:8063/simulate','POST',{'telegramId':'123456789','text':text},
      headers={'X-Bot-Secret':secret})

if args.phase=='setup':
    before=request(api+'/requests',token=client)
    code=request(api+'/telegram/link-code','POST',token=client)['code']
    assert 'associé' in bot('/link '+code)
    bot('/credit 25000 36'); bot('/cancel'); bot('/confirm')
    assert len(request(api+'/requests',token=client))==len(before)
    a=request(api+'/requests','POST',{'amount':12000,'months':24},client)['reference']
    bot('/credit 25000 36')
    answer=bot('/confirm')
    b=answer.split('Référence : ')[-1]
    assert b!=a and any(r['reference']==b for r in request(api+'/requests',token=client))
    request(api+'/requests/'+b,token=other,expected=(403,404))
    request(api+'/advisor/dashboard',token=client,expected=403)
    request(api+'/advisor/requests/'+b+'/decision','POST',{'status':'ACCEPTED','reason':'Test'},client,expected=403)
    assert {a,b}.issubset({r['reference'] for r in request(api+'/advisor/requests',token=advisor)})
    state.write_text(json.dumps({'angular':a,'telegram':b}),encoding='utf-8')
    print('OK : dépôt Angular et Telegram, annulation, isolation et droits vérifiés.')
elif args.phase=='decide':
    s=json.loads(state.read_text(encoding='utf-8'))
    r=request(api+'/advisor/requests/'+s['telegram']+'/decision','POST',{'status':'ACCEPTED','reason':'Dossier complet'},advisor)
    assert r['status']=='ACCEPTED'
    print('OK : décision enregistrée pour '+s['telegram'])
elif args.phase=='verify':
    s=json.loads(state.read_text(encoding='utf-8'))
    import time
    for _ in range(30):
        rows=request(gateway+'/notification-service/api/notifications',token=client)
        hits=[r for r in rows if r['reference']==s['telegram']]
        if hits: break
        time.sleep(2)
    assert len(hits)==1
    assert request(api+'/requests/'+s['telegram'],token=client)['status']=='ACCEPTED'
    stats=request(api+'/advisor/dashboard',token=advisor)
    assert stats['accepted']>=1
    s['eventId']=hits[0]['eventId']; state.write_text(json.dumps(s),encoding='utf-8')
    print('OK : notification unique, statut et tableau de bord vérifiés.')
else:
    s=json.loads(state.read_text(encoding='utf-8'))
    owner=__import__('base64').urlsafe_b64decode(client.split('.')[1]+'===')
    event={'eventId':s['eventId'],'type':'DECIDED','reference':s['telegram'],
           'owner':json.loads(owner)['sub'],'status':'ACCEPTED'}
    if os.environ.get('KAFKA_HOME'):
        cmd=['java','-cp',os.environ['KAFKA_HOME']+'/libs/*','kafka.tools.ConsoleProducer',
             '--bootstrap-server',os.environ.get('KAFKA_BOOTSTRAP','localhost:19092'),'--topic','credit-events']
    else:
        cmd=['docker','compose','-p','sd-projet-suite','exec','-T','kafka','kafka-console-producer',
             '--bootstrap-server','kafka:29092','--topic','credit-events']
    cmd+=['--property','parse.key=true','--property','key.separator=|']
    subprocess.run(cmd,input=s['telegram']+'|'+json.dumps(event)+'\n',text=True,check=True)
    print('Événement rejoué. Relancer verify après consommation.')
