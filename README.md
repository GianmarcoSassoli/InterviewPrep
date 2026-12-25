# InterviewPrep

Ripasso dei NeetCode 150 con ripetizione spaziata. Gira solo sul tuo computer.

## Cosa fa

- **Oggi:** revisioni arretrate, revisioni di oggi e un problema nuovo, in ordine di priorità. Finito tutto, propone il successivo.
- **Problema:** prima indovini pattern e complessità, poi registri come è andata. Le risposte corrette compaiono solo dopo il salvataggio. Si può annullare l'ultimo tentativo.
- **Problemi:** i 150 nel loro ordine, con ricerca, filtri, link a LeetCode e al video NeetCode. Il pattern non compare.
- **Pattern:** 18 schede con segnali, idea, template e consigli in Java.
- **Interview:** applicazioni Spring Boot con interfaccia web, ognuna con un ticket, un livello e un assistente AI. Codice, terminali, anteprima e test in una sola pagina, con cronometro.
- **Progressi:** problemi fatti e solidi, ipotesi indovinate, errori più frequenti, risultati per pattern.
- **Backup:** esporta e importa tutti i progressi, comprese le consegne delle interview.

## Avvio

Serve Node.js 20.19 o successivo (con la versione 22, almeno 22.12).

Per le interview servono anche:

- un JDK 21 o successivo (`java -version`);
- Claude Code, con l'accesso fatto sul tuo abbonamento (`claude auth status --text`).

```
npm install     # la prima volta e dopo ogni aggiornamento
npm run dev     # ogni volta che la usi
```

Si apre da sola su http://localhost:5173. Per chiuderla premi Ctrl+C nel terminale.

## I tuoi dati

I progressi stanno in `dati/progressi.json`, dentro questa cartella. Il file nasce al primo salvataggio.

- Qualunque browser di questo computer vede gli stessi progressi, anche con due aperti insieme.
- Cancellare i dati del browser non cancella nulla.
- Se sposti o reinstalli l'app, porta con te la cartella `dati`.
- L'app salva solo mentre `npm run dev` è attivo. Se lo chiudi per sbaglio, un avviso te lo dice.

Per una copia di sicurezza basta copiare quel file, oppure usare la pagina Backup.

La cartella `dati` e le copie esportate dalla pagina Backup sono escluse da Git: restano solo sul tuo computer.

## Interview

1. Dal menu apri Interview e premi Inizia. L'app copia il progetto in `interview/lavoro` e fa partire il cronometro.
2. Leggi il README a destra: in fondo c'è il ticket.
3. Avvia backend e frontend nei due terminali, con i comandi del README, e guarda il problema in Anteprima.
4. Correggi il codice, chiedi all'assistente, lancia i test.
5. Premi Consegna. Se passano tutti i test originali, il tempo viene salvato in `dati/interview.json`.

- L'assistente sa quali file e funzioni ci sono e chi chiama chi. Legge il codice solo dei file che hai aperto (gli ultimi 7) e di quelli che citi con @ (al massimo 3). Non modifica nulla.
- Se chiedi quali file attraversa un'azione, risponde solo con file e funzioni. Per sapere come funziona una parte, apri o cita il suo file.
- I nomi di file e funzioni, il codice che legge e le ultime 200 righe del terminale vanno ad Anthropic: non stampare password nel terminale.
- Puoi aprire lo stesso progetto in Eclipse: `interview/lavoro/<sfida>/progetto/backend`, come progetto Maven.
- Non aprire `interview/soluzioni` prima di aver finito.

## Regole

| Come l'hai risolto | Prossima volta |
| --- | --- |
| Nuovo, da solo | dopo 3 giorni |
| Revisione, da solo | intervallo successivo: 1, 3, 7, 21, 45 giorni, poi sempre 45 |
| Con aiuto o soluzione letta | il giorno dopo, ricominciando da capo |
| Da solo, prima della scadenza | non cambia nulla |

Pattern e complessità, giusti o sbagliati, non cambiano mai la data.

## Dove mettere le mani

```
src/data/        problemi.json   i 150 problemi, con le risposte: attenzione agli spoiler
                 pattern.ts      le 18 schede in Java
                 etichette.ts    categorie di errore ed elenco delle complessità
src/logica/      le regole, senza interfaccia: applicaEsito, listaDiOggi, confrontaIpotesi
src/db/          progressi in memoria, annullamento, backup
server/          legge e scrive dati/progressi.json
server/interview/  file, terminali, test, consegna e assistente (le sue regole sono in assistente.ts)
interview/sfide/   i progetti di partenza delle interview
src/schermate/   le pagine
src/stile.css    colori e caratteri
tests/           npm test
```
