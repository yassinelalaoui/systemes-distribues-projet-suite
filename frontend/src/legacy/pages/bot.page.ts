import { CommonModule } from '@angular/common';
import { HttpEvent, HttpEventType } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { EbankApiService } from '../services/ebank-api.service';

interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
}

@Component({ selector: 'app-bot-page', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './bot.page.html', styleUrl: './bot.page.css' })
export class BotPage {
  private readonly api = inject(EbankApiService);
  private readonly conversationId = this.readConversationId();
  query = '';
  messages: ChatMessage[] = [];
  waiting = false;
  error = '';

  askSuggestion(text: string): void {
    this.query = text;
    this.submit();
  }

  submit(): void {
    const question = this.query.trim();
    if (!question || this.waiting) return;

    this.messages = [...this.messages, { role: 'user', content: question }, { role: 'assistant', content: '' }];
    this.query = '';
    this.error = '';
    this.waiting = true;

    let lastRaw = '';
    let pendingFrame = '';
    const assistantIndex = this.messages.length - 1;
    const appendSse = (responseText: string) => {
      const delta = responseText.startsWith(lastRaw) ? responseText.slice(lastRaw.length) : responseText;
      lastRaw = responseText.startsWith(lastRaw) ? responseText : lastRaw + responseText;
      pendingFrame += delta;
      const frames = pendingFrame.split(/\r?\n\r?\n/);
      pendingFrame = frames.pop() ?? '';
      for (const frame of frames) this.appendFrame(frame, assistantIndex);
    };

    this.api.askStreaming(question, this.conversationId).subscribe({
      next: (event: HttpEvent<string>) => {
        if (event.type === HttpEventType.DownloadProgress && event.partialText !== undefined) {
          appendSse(event.partialText);
        } else if (event.type === HttpEventType.Response && event.body && !lastRaw) {
          appendSse(event.body);
          if (pendingFrame) this.appendFrame(pendingFrame, assistantIndex);
          pendingFrame = '';
        }
      },
      error: () => {
        this.error = 'Le chatbot ne répond pas. Vérifiez que le service ebankbot, les serveurs MCP et OPENAI_API_KEY sont configurés.';
        this.waiting = false;
      },
      complete: () => { this.waiting = false; },
    });
  }

  private appendFrame(frame: string, index: number): void {
    const data = frame.split(/\r?\n/).filter(line => line.startsWith('data:')).map(line => line.slice(5).replace(/^ /, '')).join('\n');
    if (!data || data === '[DONE]') return;
    this.messages[index].content += data;
    this.messages = [...this.messages];
  }

  private readConversationId(): string {
    const key = 'ebank-conversation-id';
    const existing = sessionStorage.getItem(key);
    if (existing) return existing;
    const created = crypto.randomUUID();
    sessionStorage.setItem(key, created);
    return created;
  }
}
