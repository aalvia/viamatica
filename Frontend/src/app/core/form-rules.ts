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

function valueOf(control: AbstractControl): string {
  return String(control.value ?? '');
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
    return 'El correo debe incluir un nombre, un @ y un dominio. Ejemplo: andy@correo.com';
  }
  if (name === 'username') {
    return usernameError(valueOf(control));
  }
  if (name === 'password') {
    return passwordError(valueOf(control));
  }
  if (name === 'identification') {
    const value = valueOf(control);
    return `La identificación debe tener entre 10 y 13 dígitos, solo números. Ahora tiene ${value.length}.`;
  }
  if (name === 'phoneNumber') {
    return 'El teléfono debe empezar con 09 y tener al menos 10 dígitos. Ejemplo: 0991234567';
  }
  if (control.errors['minlength'] || control.errors['maxlength']) {
    const length = valueOf(control).length;
    return name === 'referenceAddress'
      ? `La referencia debe tener entre 20 y 100 caracteres. Ahora tiene ${length}.`
      : `La dirección debe tener entre 20 y 100 caracteres. Ahora tiene ${length}.`;
  }
  return 'El valor no cumple el formato';
}

function usernameError(value: string): string {
  const problems: string[] = [];
  if (value.length < 8 || value.length > 20) {
    problems.push(`tiene ${value.length} caracteres y debe tener entre 8 y 20`);
  }
  if (!/\d/.test(value)) {
    problems.push('le falta al menos un número');
  }
  if (!/[A-Za-z]/.test(value)) {
    problems.push('le falta al menos una letra');
  }
  if (/[^A-Za-z0-9]/.test(value)) {
    problems.push('tiene espacios o símbolos, y solo se permiten letras y números');
  }
  const detail = problems.length ? ` ${value || 'El valor'} ${problems.join(' y ')}.` : '';
  return `El usuario debe tener entre 8 y 20 caracteres, solo letras y números, y al menos un número.${detail} Ejemplo: Andy1234.`;
}

function passwordError(value: string): string {
  const problems: string[] = [];
  if (value.length < 8 || value.length > 30) {
    problems.push(`tiene ${value.length} caracteres y debe tener entre 8 y 30`);
  }
  if (!/[A-Z]/.test(value)) {
    problems.push('le falta una letra mayúscula');
  }
  if (!/\d/.test(value)) {
    problems.push('le falta un número');
  }
  const detail = problems.length ? ` La contraseña ${problems.join(' y ')}.` : '';
  return `La contraseña debe tener entre 8 y 30 caracteres, una mayúscula y un número.${detail}`;
}
