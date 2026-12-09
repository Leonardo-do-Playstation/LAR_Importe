import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ConvidarAdministradorRequest {
  nome: string;
  email: string;
  codigoAdmin: string;
}

export interface AtivarAdministradorRequest {
  token: string;
  senha: string;
  confirmarSenha: string;
}

export interface MensagemResponse {
  mensagem: string;
}

@Injectable({ providedIn: 'root' })
export class AdministradorService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/admin/administradores`;

  convidar(dados: ConvidarAdministradorRequest): Observable<MensagemResponse> {
    return this.http.post<MensagemResponse>(this.baseUrl, dados);
  }

  ativar(dados: AtivarAdministradorRequest): Observable<MensagemResponse> {
    return this.http.post<MensagemResponse>(`${this.baseUrl}/ativar`, dados);
  }
}