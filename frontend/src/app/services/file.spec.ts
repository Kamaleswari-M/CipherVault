import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';

import { FileService } from './file';

describe('FileService', () => {

  let service: FileService;

  beforeEach(() => {

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule]
    });

    service = TestBed.inject(FileService);

  });

  it('should be created', () => {

    expect(service).toBeTruthy();

  });

});