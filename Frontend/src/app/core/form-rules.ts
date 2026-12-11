import { AbstractControl, FormGroup, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';

export const Patterns = {
  username: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z0-9]{8,20}$/,
  password: /^(?=.*[A-Z])(?=.*\d).{8,30}$/,
  identification: /^\d{10,13}$/,
  phone: /^09\d{8,}$/,
  turn: /^[A-Z]{2}\d{4}$/,
};

export const usernameValidators = [Validators.required, Validators.pattern(Patterns.username)];
export const passwordValidators = [Validators.required, Validators.pattern(Patterns.password)];
export const identificationValidators = [Validators.required, Validators.pattern(Patterns.identification)];
export const phoneValidators = [Validators.required, Validators.pattern(Patterns.phone)];
export const addressValidators = [Validators.required, Validators.minLength(20), Validators.maxLength(100)];

export function optionalPassword(): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = control.value as string;
    if (!value) {
      return null;
    }
    return Patterns.password.test(value) ? null : { pattern: true };
  };
}

export function fieldError(form: FormGroup, name: string): string | null {
  const control = form.get(name);
  if (!control || !control.touched || !control.errors) {
    return null;
  }
  if (control.errors['required']) {
    return 'Completa este campo antes de continuar';
  }
  if (control.errors['email']) {
    return 'El correo no cumple el formato';
  }
  if (control.errors['minlength'] || control.errors['maxlength']) {
    return name === 'referenceAddress'
      ? 'La referencia de la dirección no cumple el formato'
      : 'La dirección no cumple el formato';
  }
  if (name === 'username') {
    return 'El nombre de usuario no cumple el formato';
  }
  if (name === 'password') {
    return 'La contraseña no cumple el formato';
  }
  if (name === 'identification') {
    return 'La identificación no cumple el formato';
  }
  if (name === 'phoneNumber') {
    return 'El teléfono no cumple el formato';
  }
  return 'El valor no cumple el formato';
}
