import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';

type PersonType = 'PHYSICAL' | 'LEGAL';
type TransferType = 'NORMAL' | 'INSTANT';
type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

interface Beneficiary {
  id: string;
  firstName: string;
  lastName: string;
  rib: string;
  personType: PersonType;
}

interface Transfer {
  id: string;
  beneficiaryId: string;
  debitAccountRib: string;
  amount: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  beneficiaries: Beneficiary[] = [];
  transfers: Transfer[] = [];
  busy = false;
  notice = '';
  error = '';
  chatMessage = '';
  chatAnswer = '';

  beneficiaryForm = {
    firstName: '', lastName: '', rib: '', personType: 'PHYSICAL' as PersonType
  };
  transferForm = {
    beneficiaryId: '', debitAccountRib: '', amount: 101, description: '',
    date: new Date().toISOString().slice(0, 16), type: 'NORMAL' as TransferType
  };

  constructor(private readonly http: HttpClient) { }

  ngOnInit(): void { void this.reload(); }

  async reload(): Promise<void> {
    this.error = '';
    try {
      const [beneficiaries, transfers] = await Promise.all([
        firstValueFrom(this.http.get<Beneficiary[]>('/api/beneficiaries')),
        firstValueFrom(this.http.get<Transfer[]>('/api/transfers'))
      ]);
      this.beneficiaries = beneficiaries;
      this.transfers = transfers;
      if (!this.transferForm.beneficiaryId && beneficiaries.length) {
        this.transferForm.beneficiaryId = beneficiaries[0].id;
      }
    } catch (error: unknown) {
      this.error = this.message(error, 'Impossible de joindre les services. Vérifie qu’ils sont démarrés.');
    }
  }

  async createBeneficiary(): Promise<void> {
    await this.run(async () => {
      await firstValueFrom(this.http.post('/api/beneficiaries', this.beneficiaryForm));
      this.beneficiaryForm = { firstName: '', lastName: '', rib: '', personType: 'PHYSICAL' };
      this.notice = 'Bénéficiaire envoyé. La liste se met à jour après la projection.';
      await this.refreshAfterProjection();
    });
  }

  async createTransfer(): Promise<void> {
    await this.run(async () => {
      const payload = { ...this.transferForm, date: this.transferForm.date + ':00' };
      await firstValueFrom(this.http.post('/api/transfers', payload));
      this.notice = 'Virement envoyé avec le statut PENDING.';
      await this.refreshAfterProjection();
    });
  }

  async transition(transfer: Transfer, action: 'execute' | 'reject' | 'cancel'): Promise<void> {
    await this.run(async () => {
      const url = `/api/transfers/${transfer.id}/${action}`;
      if (action === 'reject') {
        await firstValueFrom(this.http.patch(url, { reason: 'Rejeté par le client' }));
      } else {
        await firstValueFrom(this.http.patch(url, {}));
      }
      this.notice = `Commande « ${action} » envoyée.`;
      await this.refreshAfterProjection();
    });
  }

  async askAssistant(): Promise<void> {
    const message = this.chatMessage.trim();
    if (!message) return;
    await this.run(async () => {
      const response = await firstValueFrom(this.http.post<{ answer: string }>('/api/chat', { message }));
      this.chatAnswer = response.answer;
      this.chatMessage = '';
    });
  }

  beneficiaryName(id: string): string {
    const beneficiary = this.beneficiaries.find(item => item.id === id);
    return beneficiary ? `${beneficiary.firstName} ${beneficiary.lastName}` : id;
  }

  private async refreshAfterProjection(): Promise<void> {
    await new Promise(resolve => setTimeout(resolve, 500));
    await this.reload();
  }

  private async run(action: () => Promise<void>): Promise<void> {
    this.busy = true;
    this.error = '';
    this.notice = '';
    try {
      await action();
    } catch (error: unknown) {
      this.error = this.message(error, 'La requête a échoué.');
    } finally {
      this.busy = false;
    }
  }

  private message(error: unknown, fallback: string): string {
    if (typeof error === 'object' && error !== null && 'error' in error) {
      const body = (error as { error?: { detail?: string; message?: string } }).error;
      return body?.detail ?? body?.message ?? fallback;
    }
    return fallback;
  }
}
