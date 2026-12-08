import { Component, viewChild } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { MatFormField } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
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
});
