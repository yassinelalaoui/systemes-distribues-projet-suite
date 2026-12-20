import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

import { keycloak } from './auth';
interface Credit { reference: string; amount: number; months: number; channel: string; status: string; reason: string }
@Component({
  selector: 'credit-app', standalone: true, imports: [FormsModule, CommonModule],
  template: `
    <main *ngIf="signed">
      <p class="message" role="status">{{ message }}</p>
      <section *ngIf="client"><h2>Nouvelle demande</h2>
        <form (ngSubmit)="review()"><label>Montant <input type="number" name="amount" min="1" max="100000000" [(ngModel)]="amount" required></label>
        <label>Durée en mois <input type="number" name="months" min="1" max="360" [(ngModel)]="months" required></label>
        <button>Vérifier</button></form>
        <div *ngIf="confirming"><p>Confirmer {{ amount }} sur {{ months }} mois ?</p><button (click)="submit()">Confirmer le dépôt</button><button (click)="confirming=false">Annuler</button></div>
      </section>
      <section *ngIf="client"><h2>Lier Telegram</h2><p>Générez un code puis envoyez /link suivi du code au bot en conversation privée.</p>
        <button (click)="link()">Générer un code</button><strong>{{ code }}</strong></section>
      <section *ngIf="client"><h2>Mes demandes</h2><button (click)="refresh()">Actualiser</button>
        <article *ngFor="let r of rows">{{ r.reference }} · {{ r.amount }} · {{ r.months }} mois · {{ r.status }} · {{ r.channel }} · {{ r.reason }}</article>
        <h3>Notifications</h3><article *ngFor="let n of notifications">{{ n.reference }} · {{ n.status }}</article>
      </section>
      <section *ngIf="advisor"><h2>Conseiller</h2>
        <label>Du <input type="date" [(ngModel)]="from"></label><label>Au inclus <input type="date" [(ngModel)]="to"></label>
        <button (click)="refresh()">Filtrer</button>
        <p>En attente {{ stats.pending }} · Acceptées {{ stats.accepted }} · Refusées {{ stats.refused }} · Délai moyen {{ stats.averageSeconds }} s</p>
        <article *ngFor="let r of rows">{{ r.reference }} · {{ r.amount }} · {{ r.months }} mois · {{ r.status }} · {{ r.channel }}
          <div *ngIf="r.status==='PENDING'"><input [(ngModel)]="reasons[r.reference]" placeholder="Motif">
          <button (click)="decide(r,'ACCEPTED')">Accepter</button><button (click)="decide(r,'REFUSED')">Refuser</button></div>
          <p>{{ r.reason }}</p></article>
      </section>
    </main>`
})
export class CreditApp {
  signed = Boolean(keycloak.authenticated);
  username = keycloak.tokenParsed?.['preferred_username'] ?? '';
  client = keycloak.hasRealmRole('client');
  advisor = keycloak.hasRealmRole('advisor');
  amount = 10000; months = 24; confirming = false; code = ''; message = '';
  rows: Credit[] = []; notifications: {reference:string;status:string}[] = [];
  stats = {pending:0,accepted:0,refused:0,averageSeconds:0}; reasons: Record<string,string> = {}; from=''; to='';
  constructor() { if(this.signed) void this.refresh(); }
  login() { void keycloak.login(); }
  logout() { void keycloak.logout({redirectUri:location.origin}); }
  async api(path:string, method='GET', body?:unknown):Promise<any> {
    await keycloak.updateToken(30);
    const response=await fetch('http://localhost:9999'+path,{method,headers:{Authorization:'Bearer '+keycloak.token,'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});
    if(!response.ok) throw new Error('Erreur HTTP '+response.status);
    return response.json();
  }
  async run(action:()=>Promise<void>) { try { this.message=''; await action(); } catch(e) { this.message=String(e); } }
  review() { this.confirming=true; }
  submit() { void this.run(async()=>{ const r=await this.api('/credit-service/api/requests','POST',{amount:this.amount,months:this.months}); this.confirming=false; await this.refresh(); this.message='Référence : '+r.reference; }); }
  link() { void this.run(async()=>{ this.code=(await this.api('/credit-service/api/telegram/link-code','POST')).code; }); }
  decide(r:Credit,status:string) { void this.run(async()=>{ await this.api('/credit-service/api/advisor/requests/'+r.reference+'/decision','POST',{status,reason:this.reasons[r.reference]}); await this.refresh(); }); }
  async refresh() {
    await this.run(async()=>{
      if(this.client) { this.rows=await this.api('/credit-service/api/requests'); this.notifications=await this.api('/notification-service/api/notifications'); }
      if(this.advisor) {
        this.rows=await this.api('/credit-service/api/advisor/requests');
        const q=new URLSearchParams();
        if(this.from) q.set('from',new Date(this.from+'T00:00:00Z').toISOString());
        if(this.to) { const d=new Date(this.to+'T00:00:00Z'); d.setUTCDate(d.getUTCDate()+1); q.set('to',d.toISOString()); }
        this.stats=await this.api('/credit-service/api/advisor/dashboard?'+q);
      }
    });
  }
}
