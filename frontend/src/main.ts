import { Component } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, RouterLink, RouterOutlet } from '@angular/router';
import { keycloak } from './auth';
import { CreditApp } from './credit-app';
import { AccountsPage } from './legacy/pages/accounts.page';
import { CustomersPage } from './legacy/pages/customers.page';
import { BotPage } from './legacy/pages/bot.page';

@Component({selector:'credit-app',standalone:true,imports:[RouterLink,RouterOutlet],template:`
  <header><h1>E-Bank · GLSID</h1>
    <a routerLink="/">Crédit</a>
    @if(advisor) { <a routerLink="/accounts">Comptes</a><a routerLink="/customers">Clients</a><a routerLink="/bot">Assistant</a> }
    @if(signed) { <button (click)="logout()">Déconnexion</button> }
    @else { <button (click)="login()">Connexion</button> }
  </header><router-outlet />`})
class Shell {
  signed=Boolean(keycloak.authenticated); advisor=keycloak.hasRealmRole('advisor');
  login() { void keycloak.login(); }
  logout() { void keycloak.logout({redirectUri:location.origin}); }
}
keycloak.init({onLoad:'check-sso',checkLoginIframe:false,pkceMethod:'S256'}).then(()=>{
  const authInterceptor: import('@angular/common/http').HttpInterceptorFn=(req,next)=>{
    if(req.url.startsWith('http://localhost:9999') && keycloak.token)
      return next(req.clone({setHeaders:{Authorization:'Bearer '+keycloak.token}}));
    return next(req);
  };
  return bootstrapApplication(Shell,{providers:[
    provideHttpClient(withInterceptors([authInterceptor])),
    provideRouter([{path:'',component:CreditApp},{path:'accounts',component:AccountsPage},
      {path:'customers',component:CustomersPage},{path:'bot',component:BotPage},{path:'**',redirectTo:''}])
  ]});
}).catch(console.error);
