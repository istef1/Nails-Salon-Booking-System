# Nails Salon Appointments
### Stefana Ivanik

## Descriere
În prezent, procesul de programare în saloanele de manichiură este adesea manual și ineficient. Nail Salon Appointments este o aplicație desktop dezvoltată în Java SE care optimizează interacțiunea dintre Nail Tech și cliente. 

Problema principală este dificultatea de a vizualiza disponibilitatea în timp real și lipsa unui sistem care să ajute clienta în alegerea modelului potrivit. Aplicația utilizează Inteligența Artificială (AI) pentru a analiza cuvinte cheie și imagini, oferind sugestii personalizate de pe Pinterest.

## Obiective
Scopul principal al aplicației este eficientizarea procesului de programare și îmbunătățirea experienței clientelor prin tehnologie. Obiectivele specifice sunt:

Digitalizarea gestionării orarului: Înlocuirea agendelor fizice cu un sistem automatizat de tip calendar (Grid) dezvoltat în JavaFX.

Implementarea unui sistem de loialitate: Monitorizarea automată a numărului de vizite în baza de date MySQL pentru aplicarea de reduceri clienților fideli.

Asistență în alegerea modelului prin AI: Integrarea unei funcții de analiză a formei mâinii și generarea de sugestii vizuale (Pinterest) bazate pe cuvinte cheie.

Persistența securizată a datelor: Utilizarea unui server MySQL pentru stocarea profilurilor de clienți și a istoricului programărilor, asigurând integritatea datelor prin relații între tabele.

Interfață utilizator intuitivă: Crearea unor fluxuri de lucru separate pentru Administrator (Nail Tech) și Clienți, facilitând comunicarea rapidă.
## Arhitectura


![Diagrama UML Clase](diagrama_UML.png)


## Functionalitati/Exemple utilizare
Aplicația oferă funcționalități distincte pentru cele două tipuri de utilizatori:
- **Gestionare Programări**(Nail Tech/Admin): Administratorul poate adăuga sloturi libere în calendar, poate aproba sau respinge cererile de programare și poate vizualiza detaliile încărcate de clientă.
- **Solicitare Programare** (Client): Clienta vizualizează calendarul, alege un slot liber și introduce cuvinte cheie (ex: "nuntă", "sclipici") pentru a primi sugestii.
- **Facilitate AI & Pinterest**: Sistemul generează automat link-uri către Pinterest bazate pe preferințele clientei.
- **Analiza Morfologică a Mâinii** (AI): Sistemul integrează o metodă de procesare a imaginilor care analizează proporțiile mâinii clientei. Pe baza acestei analize, AI-ul clasifică automat tipul de mână și recomandă forma optimă a unghiilor (ex: migdală pentru degete subțiri sau ovală pentru degete scurte).
- **Sistem de Loialitate**: Incrementarea automată a numărului de vizite în baza de date MySQL la fiecare programare finalizată, oferind reduceri la un prag stabilit.
- **Încărcare Imagine**: Clienta poate încărca o poză cu mâna sau modelul dorit pentru previzualizarea tehnicianului.

### Resurse
Markdown Guide, [Online] Available: https://www.markdownguide.org/basic-syntax/ [accesed: Mar 14, 1706]
