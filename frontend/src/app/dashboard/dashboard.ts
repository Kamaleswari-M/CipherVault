import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MatToolbarModule } from '@angular/material/toolbar';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Router } from '@angular/router';
import { FileService } from '../services/file';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatToolbarModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  private fileService = inject(FileService);
private router = inject(Router);
  selectedFile!: File;

  files: any[] = [];
  sharedFiles: any[] = [];

  ngOnInit(): void {

  this.loadFiles();

  this.loadSharedFiles();

}

  loadFiles() {

    this.fileService.getMyFiles().subscribe({

      next: (response) => {

        this.files = response;

      },

      error: (err) => {

        alert(err.error);

      }

    });

  }

  loadSharedFiles() {

  this.fileService.getSharedFiles().subscribe({

    next: (response) => {

      this.sharedFiles = response;

    },

    error: (err) => {

      alert(err.error);

    }

  });

}

shareFile(file: any) {

  const recipientEmail = prompt("Enter recipient email");

  if (!recipientEmail) {

    return;

  }

  this.fileService.shareFile({

    fileId: file.id,

    email: recipientEmail

  }).subscribe({

    next: (response) => {

      alert(response);

    },

    error: (err) => {

    console.log(err);

    alert("Status : " + err.status);

    alert("Message : " + JSON.stringify(err.error));

}

  });

}

  onFileSelected(event: Event) {

    const input = event.target as HTMLInputElement;

    if (input.files && input.files.length > 0) {

      this.selectedFile = input.files[0];

    }

  }

  uploadFile() {

    if (!this.selectedFile) {

      alert('Please select a file.');

      return;

    }

    this.fileService.upload(this.selectedFile).subscribe({

      next: (response) => {

        alert(response);

        this.loadFiles();

      },

      error: (err) => {

        alert(err.error);

      }

    });

  }
  downloadFile(file: any) {

  this.fileService.downloadFile(file.id).subscribe({

    next: (blob: Blob) => {

      const url = window.URL.createObjectURL(blob);

      const a = document.createElement('a');

      a.href = url;
      a.download = file.fileName;

      document.body.appendChild(a);

      a.click();

      document.body.removeChild(a);

      window.URL.revokeObjectURL(url);

    },

    error: (err) => {

      console.error('Download error:', err);

      alert('Download failed');

    }

  });

}
downloadSharedFile(file: any) {

  this.fileService.downloadFile(file.id).subscribe({

    next: (blob: Blob) => {

      const url = window.URL.createObjectURL(blob);

      const a = document.createElement('a');

      a.href = url;
      a.download = file.fileName;

      document.body.appendChild(a);

      a.click();

      document.body.removeChild(a);

      window.URL.revokeObjectURL(url);

    },

    error: (err) => {

      console.error('Shared download error:', err);

      alert('Download failed');

    }

  });

}

deleteFile(file: any) {

  const confirmed = confirm(
    `Are you sure you want to delete "${file.fileName}"?`
  );

  if (!confirmed) {
    return;
  }

  this.fileService.deleteFile(file.id).subscribe({

    next: (response) => {

      alert(response);

      this.loadFiles();
    },

    error: (err) => {

      console.error('DELETE ERROR:', err);

      alert(
        'Status: ' + err.status +
        '\nError: ' + JSON.stringify(err.error)
      );
    }

  });
}

logout() {

  localStorage.removeItem('token');

  alert('Logged out successfully');

  this.router.navigate(['/login']);

}

}