import { Component, viewChild } from '@angular/core';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MatFormField } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { Api } from './api/api';
import { getVersion } from './api/fn/system/get-version';
import { appConfig } from './app.config';

@Component({
  imports: [MatFormField, MatInput],
  template: `<mat-form-field><input matInput /></mat-form-field>`,
})
class FieldWithoutMessage {
  readonly field = viewChild.required(MatFormField);
}

describe('appConfig', () => {
  it('should size the space under a field to its message, so the focus ring fits the field', () => {
    TestBed.configureTestingModule({ providers: appConfig.providers });
    const fixture = TestBed.createComponent(FieldWithoutMessage);
    fixture.detectChanges();

    expect(fixture.componentInstance.field().subscriptSizing).toBe('dynamic');
  });

  it('should call the API on the same origin, under /api, through the client generated from the contract', async () => {
    TestBed.configureTestingModule({ providers: [...appConfig.providers, provideHttpClientTesting()] });
    const httpTesting = TestBed.inject(HttpTestingController);

    const response = TestBed.inject(Api).invoke(getVersion);
    const request = httpTesting.expectOne({ method: 'GET', url: '/api/version' });
    request.flush({ version: '1.4.0' });

    expect((await response).version).toBe('1.4.0');
    httpTesting.verify();
  });
});
