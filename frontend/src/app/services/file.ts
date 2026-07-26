import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';
import { ShareFileRequest } from '../models/share-file-request';
import { SharedFileResponse } from '../models/shared-file-response';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class FileService {

  private http = inject(HttpClient);

  upload(file: File): Observable<string> {

    const formData = new FormData();

    formData.append('file', file);

    return this.http.post(
      `${environment.apiUrl}/files/upload`,
      formData,
      { responseType: 'text' }
    );

  }

  getMyFiles(): Observable<any[]> {

    return this.http.get<any[]>(
      `${environment.apiUrl}/files`
    );

  }

  downloadFile(id: number): Observable<Blob>{

  return this.http.get(
    `${environment.apiUrl}/files/download/${id}`,
    {
      responseType: 'blob'
    }
  );

}

shareFile(request: ShareFileRequest) {

  return this.http.post(
    `${environment.apiUrl}/files/share`,
    request,
    {
      responseType: 'text'
    }
  );

}

deleteFile(id: number): Observable<string> {

  return this.http.delete(
    `${environment.apiUrl}/files/${id}`,
    {
      responseType: 'text'
    }
  );

}
getSharedFiles() {

  return this.http.get<SharedFileResponse[]>(
    `${environment.apiUrl}/files/shared`
  );

}

}