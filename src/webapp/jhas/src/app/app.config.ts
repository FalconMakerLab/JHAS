import { ApplicationConfig } from '@angular/core';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';

import { routes } from './app.routes';
import { provideClientHydration } from '@angular/platform-browser';
import { provideHttpClient, withFetch } from '@angular/common/http';

/**
 * withHashLocation() - for hosting on Apche web server.
 * withComponentInputBinding() - to pass data directly from route to the @Input of the component 
 */
export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes, withHashLocation(), withComponentInputBinding()), provideClientHydration(), provideHttpClient(withFetch())]
};
