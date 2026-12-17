import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { first } from 'rxjs';
import { Postuler } from 'src/app/models/Postuler';
import Result from 'src/app/models/Result';
import { environment } from 'src/environments/environment';


@Injectable({
  providedIn: 'root'
})

export class CandidastProfService {

  constructor(private http: HttpClient) {}



public getCandidats(offset: number | undefined = undefined) {
  let url = `${environment.API_URL}/api/get-professeur-candidats/`;
  if (offset) {
    url = `${url}?limit=50&offset=${offset}`;
  }
  return new Promise<Result<Postuler>>((resolve, reject) => {
    this.http.get<Result<Postuler>>(url).pipe(first()).subscribe({
      next: (data) => {
        resolve(data);
      },
      error: (err) => {
        reject(err);
      },
    });
  });
}
}
