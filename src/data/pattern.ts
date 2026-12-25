import type { Pattern } from '../tipi'

// Schede dei 18 pattern. Il codice è Java: ogni template è un metodo, o una classe, da adattare al problema.
// Le schede non citano i problemi che usano il pattern, per non svelare la risposta.

const java = String.raw

export const PATTERN: Pattern[] = [
  {
    id: 'arrays-hashing',
    nome: 'Arrays & Hashing',
    ordine: 1,
    segnali: [
      'Devi sapere se un elemento è già comparso, o quante volte.',
      'La soluzione ingenua confronta tutte le coppie e costa O(n²).',
      'Devi raggruppare elementi che hanno qualcosa in comune.',
    ],
    idea: 'Spendi memoria per ricordare ciò che hai già visto: ogni ricerca in una HashMap costa O(1).',
    template: [
      {
        titolo: 'Contare le frequenze',
        codiceJava: java`Map<Integer, Integer> frequenze(int[] nums) {
    Map<Integer, Integer> conta = new HashMap<>();
    for (int x : nums) {
        conta.merge(x, 1, Integer::sum);
    }
    return conta;
}`,
      },
      {
        titolo: 'Raggruppare per chiave',
        codiceJava: java`List<List<String>> raggruppa(String[] parole) {
    Map<Integer, List<String>> gruppi = new HashMap<>();
    for (String p : parole) {
        int chiave = p.length(); // ciò che il gruppo ha in comune
        gruppi.computeIfAbsent(chiave, k -> new ArrayList<>()).add(p);
    }
    return new ArrayList<>(gruppi.values());
}`,
      },
      {
        titolo: 'Somme prefisse con mappa',
        codiceJava: java`// Quanti sottoarray hanno somma uguale a k.
// Funziona anche con numeri negativi.
int sottoarrayConSomma(int[] nums, int k) {
    Map<Integer, Integer> visti = new HashMap<>();
    visti.put(0, 1); // il prefisso vuoto
    int somma = 0, totale = 0;
    for (int x : nums) {
        somma += x;
        totale += visti.getOrDefault(somma - k, 0);
        visti.merge(somma, 1, Integer::sum);
    }
    return totale;
}`,
      },
    ],
    consigliJava: [
      'Se le chiavi sono poche e note, per esempio 26 lettere, usa `int[26]` con `c - \'a\'`: è più veloce di una HashMap e lo spazio è O(1).',
      'Un `int[]` non può fare da chiave: due array uguali hanno hash diversi. Usa `Arrays.toString(conta)` oppure una `List<Integer>`.',
      'Confronta due `Integer` con `equals`. L\'operatore `==` confronta i riferimenti e sbaglia fuori da -128..127.',
      '`set.add(x)` restituisce `false` se l\'elemento c\'era già: ti risparmia il `contains`.',
    ],
  },
  {
    id: 'two-pointers',
    nome: 'Two Pointers',
    ordine: 2,
    segnali: [
      'L\'array è ordinato, oppure puoi ordinarlo.',
      'Cerchi coppie o terne che raggiungono un valore.',
      'Confronti gli elementi partendo dai due estremi.',
    ],
    idea: 'Due indici si muovono in modo coordinato e ogni passo scarta possibilità che non possono essere la risposta.',
    template: [
      {
        titolo: 'Dagli estremi verso il centro',
        codiceJava: java`// L'array deve essere ordinato.
int[] coppia(int[] nums, int obiettivo) {
    int sx = 0, dx = nums.length - 1;
    while (sx < dx) {
        int somma = nums[sx] + nums[dx];
        if (somma == obiettivo) return new int[] {sx, dx};
        if (somma < obiettivo) sx++;
        else dx--;
    }
    return new int[] {-1, -1};
}`,
      },
      {
        titolo: 'Lettore e scrittore sullo stesso array',
        codiceJava: java`// Tiene un solo esemplare di ogni valore, sul posto.
// L'array deve essere ordinato.
int togliDuplicati(int[] nums) {
    int scrivi = 0;
    for (int leggi = 0; leggi < nums.length; leggi++) {
        if (leggi == 0 || nums[leggi] != nums[leggi - 1]) {
            nums[scrivi++] = nums[leggi];
        }
    }
    return scrivi; // nuova lunghezza
}`,
      },
    ],
    consigliJava: [
      'Con le terne: fissa il primo elemento e usa i due puntatori sul resto. Salta i valori uguali al precedente per evitare risposte doppie.',
      'Le condizioni `while` interne devono ripetere `sx < dx`, altrimenti gli indici si superano.',
      'La somma di due `int` può andare in overflow: usa `long` se i valori sono grandi.',
      '`Character.isLetterOrDigit(c)` e `Character.toLowerCase(c)` evitano i confronti a mano sulle stringhe.',
    ],
  },
  {
    id: 'sliding-window',
    nome: 'Sliding Window',
    ordine: 3,
    segnali: [
      'Cerchi il sottoarray o la sottostringa più lunga, più corta, o quante ce ne sono.',
      'Gli elementi devono essere contigui.',
      'Aggiungere un elemento può rompere la condizione e toglierne uno può ripristinarla.',
    ],
    idea: 'Allarga la finestra a destra; quando la condizione si rompe, restringila da sinistra. Ogni elemento entra ed esce una volta sola.',
    template: [
      {
        titolo: 'Finestra variabile, la più lunga',
        codiceJava: java`// Sottostringa più lunga con al massimo k caratteri distinti.
int piuLunga(String s, int k) {
    Map<Character, Integer> conta = new HashMap<>();
    int sx = 0, migliore = 0;
    for (int dx = 0; dx < s.length(); dx++) {
        conta.merge(s.charAt(dx), 1, Integer::sum);
        while (conta.size() > k) { // condizione rotta
            char c = s.charAt(sx++);
            if (conta.merge(c, -1, Integer::sum) == 0) conta.remove(c);
        }
        migliore = Math.max(migliore, dx - sx + 1); // finestra valida
    }
    return migliore;
}`,
      },
      {
        titolo: 'Finestra variabile, la più corta',
        codiceJava: java`// Sottoarray più corto con somma >= obiettivo. Solo numeri positivi.
int piuCorta(int[] nums, int obiettivo) {
    int sx = 0, somma = 0, migliore = Integer.MAX_VALUE;
    for (int dx = 0; dx < nums.length; dx++) {
        somma += nums[dx];
        while (somma >= obiettivo) { // valida: aggiorna, poi restringi
            migliore = Math.min(migliore, dx - sx + 1);
            somma -= nums[sx++];
        }
    }
    return migliore == Integer.MAX_VALUE ? 0 : migliore;
}`,
      },
      {
        titolo: 'Finestra di ampiezza fissa',
        codiceJava: java`int sommaMassima(int[] nums, int k) {
    int somma = 0, migliore = Integer.MIN_VALUE;
    for (int dx = 0; dx < nums.length; dx++) {
        somma += nums[dx];
        if (dx >= k) somma -= nums[dx - k]; // esce l'elemento di sinistra
        if (dx >= k - 1) migliore = Math.max(migliore, somma);
    }
    return migliore;
}`,
      },
    ],
    consigliJava: [
      'Cerchi la più lunga? Aggiorna la risposta dopo aver ristretto. Cerchi la più corta? Aggiornala mentre restringi.',
      'Per i soli caratteri ASCII usa `int[128]` indicizzato con `s.charAt(i)`.',
      'Con numeri negativi la somma non cresce più insieme alla finestra: servono le somme prefisse.',
      'Se serve il massimo della finestra, tieni gli indici in una `ArrayDeque` con valori decrescenti.',
    ],
  },
  {
    id: 'stack',
    nome: 'Stack',
    ordine: 4,
    segnali: [
      'Ci sono strutture annidate: parentesi, espressioni, percorsi.',
      'Per ogni elemento cerchi il prossimo maggiore o minore.',
      'L\'ultima cosa aperta è la prima da chiudere.',
    ],
    idea: 'Lo stack conserva ciò che aspetta ancora una risposta. Il nuovo elemento risolve quelli in cima.',
    template: [
      {
        titolo: 'Stack monotono',
        codiceJava: java`// Per ogni elemento, il prossimo più grande alla sua destra, oppure -1.
int[] prossimoMaggiore(int[] nums) {
    int[] risposta = new int[nums.length];
    Arrays.fill(risposta, -1);
    Deque<Integer> stack = new ArrayDeque<>(); // indici in attesa
    for (int i = 0; i < nums.length; i++) {
        while (!stack.isEmpty() && nums[stack.peek()] < nums[i]) {
            risposta[stack.pop()] = nums[i];
        }
        stack.push(i);
    }
    return risposta;
}`,
      },
      {
        titolo: 'Annidamenti',
        codiceJava: java`// Profondità massima delle parentesi, oppure -1 se non sono bilanciate.
int profondita(String s) {
    Deque<Integer> aperte = new ArrayDeque<>();
    int massima = 0;
    for (int i = 0; i < s.length(); i++) {
        if (s.charAt(i) == '(') {
            aperte.push(i);
            massima = Math.max(massima, aperte.size());
        } else if (s.charAt(i) == ')') {
            if (aperte.isEmpty()) return -1;
            aperte.pop();
        }
    }
    return aperte.isEmpty() ? massima : -1;
}`,
      },
    ],
    consigliJava: [
      'Usa `Deque<Integer> stack = new ArrayDeque<>()` con `push`, `pop` e `peek`. La classe `Stack` è sincronizzata e più lenta.',
      'Controlla sempre `isEmpty()` prima di `pop()` o `peek()`: `pop()` lancia un\'eccezione, `peek()` restituisce `null`.',
      'Metti nello stack gli indici, non i valori: dall\'indice ricavi anche le distanze.',
      'Nelle sottrazioni e divisioni il primo `pop()` è il secondo operando.',
    ],
  },
  {
    id: 'binary-search',
    nome: 'Binary Search',
    ordine: 5,
    segnali: [
      'L\'input è ordinato, anche solo a metà o ruotato.',
      'È richiesto O(log n).',
      'Cerchi il valore minimo, o massimo, per cui una condizione diventa vera.',
    ],
    idea: 'Se una condizione passa da falsa a vera una volta sola, dimezzando l\'intervallo trovi il punto esatto del cambio.',
    template: [
      {
        titolo: 'Trovare un valore',
        codiceJava: java`int cerca(int[] nums, int obiettivo) {
    int sx = 0, dx = nums.length - 1;
    while (sx <= dx) {
        int centro = sx + (dx - sx) / 2;
        if (nums[centro] == obiettivo) return centro;
        if (nums[centro] < obiettivo) sx = centro + 1;
        else dx = centro - 1;
    }
    return -1;
}`,
      },
      {
        titolo: 'Primo elemento che soddisfa la condizione',
        codiceJava: java`// Primo indice con valore >= obiettivo, oppure nums.length.
int primo(int[] nums, int obiettivo) {
    int sx = 0, dx = nums.length; // dx è escluso
    while (sx < dx) {
        int centro = sx + (dx - sx) / 2;
        if (nums[centro] >= obiettivo) dx = centro; // può essere lui
        else sx = centro + 1;
    }
    return sx;
}`,
      },
      {
        titolo: 'Ricerca sulla risposta',
        codiceJava: java`// Capacità minima per spedire tutti i pesi, in ordine, entro i giorni dati.
int capacitaMinima(int[] pesi, int giorni) {
    int sx = Arrays.stream(pesi).max().getAsInt();
    int dx = Arrays.stream(pesi).sum();
    while (sx < dx) {
        int centro = sx + (dx - sx) / 2;
        if (basta(pesi, giorni, centro)) dx = centro;
        else sx = centro + 1;
    }
    return sx;
}

boolean basta(int[] pesi, int giorni, int capacita) {
    int usati = 1, carico = 0;
    for (int p : pesi) {
        if (carico + p > capacita) {
            usati++;
            carico = 0;
        }
        carico += p;
    }
    return usati <= giorni;
}`,
      },
    ],
    consigliJava: [
      'Scrivi `sx + (dx - sx) / 2`: `(sx + dx) / 2` può andare in overflow.',
      'Scegli un solo schema e tienilo: `sx <= dx` con `dx = centro - 1`, oppure `sx < dx` con `dx = centro`. Mescolarli crea cicli infiniti.',
      'Per arrotondare una divisione per eccesso tra interi positivi: `(a + b - 1) / b`.',
      '`TreeMap.floorKey(x)` e `ceilingKey(x)` fanno una ricerca binaria su dati che cambiano.',
    ],
  },
  {
    id: 'linked-list',
    nome: 'Linked List',
    ordine: 6,
    segnali: [
      'L\'input è una lista di nodi collegati.',
      'Devi invertire, unire, dividere o togliere nodi sul posto.',
      'Cerchi la metà, un ciclo o l\'ennesimo nodo dalla fine.',
    ],
    idea: 'Cambia i collegamenti, non i valori. Salva il nodo successivo prima di staccarlo.',
    template: [
      {
        titolo: 'Invertire',
        codiceJava: java`ListNode inverti(ListNode testa) {
    ListNode precedente = null, corrente = testa;
    while (corrente != null) {
        ListNode successivo = corrente.next; // prima salva
        corrente.next = precedente;
        precedente = corrente;
        corrente = successivo;
    }
    return precedente; // nuova testa
}`,
      },
      {
        titolo: 'Lento e veloce',
        codiceJava: java`// Nodo centrale. Con un numero pari di nodi, il secondo dei due centrali.
ListNode meta(ListNode testa) {
    ListNode lento = testa, veloce = testa;
    while (veloce != null && veloce.next != null) {
        lento = lento.next;
        veloce = veloce.next.next;
    }
    return lento;
}`,
      },
      {
        titolo: 'Nodo fittizio davanti alla testa',
        codiceJava: java`// Toglie tutti i nodi con un certo valore, anche se è la testa.
ListNode togli(ListNode testa, int valore) {
    ListNode fittizio = new ListNode(0, testa);
    ListNode precedente = fittizio;
    while (precedente.next != null) {
        if (precedente.next.val == valore) {
            precedente.next = precedente.next.next;
        } else {
            precedente = precedente.next;
        }
    }
    return fittizio.next;
}`,
      },
    ],
    consigliJava: [
      'Il nodo fittizio elimina i casi speciali sulla testa: usalo ogni volta che la testa può cambiare.',
      'Con lento e veloce controlla `veloce != null && veloce.next != null`, in quest\'ordine.',
      'Quando dividi una lista, chiudi la prima parte con `nodo.next = null`, altrimenti resta un ciclo.',
      'Confronta i nodi con `==`: ti interessa se è lo stesso nodo, non se ha lo stesso valore.',
    ],
  },
  {
    id: 'trees',
    nome: 'Trees',
    ordine: 7,
    segnali: [
      'L\'input è un albero binario o un BST.',
      'La risposta di un nodo dipende da quella dei suoi figli.',
      'Ti servono livelli, profondità, percorsi o antenati.',
    ],
    idea: 'Chiediti cosa deve restituire un sottoalbero al padre. Scritto quello, la ricorsione fa il resto.',
    template: [
      {
        titolo: 'DFS che restituisce un valore',
        codiceJava: java`// Somma di tutti i valori: ogni nodo combina le risposte dei figli.
int somma(TreeNode nodo) {
    if (nodo == null) return 0;
    int sinistra = somma(nodo.left);
    int destra = somma(nodo.right);
    return nodo.val + sinistra + destra;
}`,
      },
      {
        titolo: 'DFS che porta informazioni verso il basso',
        codiceJava: java`// Esiste un percorso radice-foglia con questa somma?
boolean percorso(TreeNode nodo, int resto) {
    if (nodo == null) return false;
    resto -= nodo.val;
    if (nodo.left == null && nodo.right == null) return resto == 0;
    return percorso(nodo.left, resto) || percorso(nodo.right, resto);
}`,
      },
      {
        titolo: 'BFS per livelli',
        codiceJava: java`// Media dei valori di ogni livello.
List<Double> medie(TreeNode radice) {
    List<Double> risposta = new ArrayList<>();
    if (radice == null) return risposta;
    Queue<TreeNode> coda = new ArrayDeque<>();
    coda.offer(radice);
    while (!coda.isEmpty()) {
        int quanti = coda.size(); // va letto prima del ciclo
        double somma = 0;
        for (int i = 0; i < quanti; i++) {
            TreeNode nodo = coda.poll();
            somma += nodo.val;
            if (nodo.left != null) coda.offer(nodo.left);
            if (nodo.right != null) coda.offer(nodo.right);
        }
        risposta.add(somma / quanti);
    }
    return risposta;
}`,
      },
    ],
    consigliJava: [
      'Il primo caso è sempre `if (nodo == null)`.',
      '`ArrayDeque` non accetta `null`: controlla i figli prima di `offer`.',
      'Se devi restituire una cosa e aggiornarne un\'altra, tieni la seconda in un campo della classe.',
      'Nei BST la visita in ordine (sinistra, nodo, destra) dà i valori ordinati.',
      'Per i limiti di un BST usa `Long` o `Integer` con `null`: `Integer.MIN_VALUE` può essere un valore valido.',
    ],
  },
  {
    id: 'heap',
    nome: 'Heap / Priority Queue',
    ordine: 8,
    segnali: [
      'Ti servono i k elementi più grandi, più piccoli o più vicini.',
      'Devi prendere più volte il minimo o il massimo mentre i dati cambiano.',
      'Devi unire più sorgenti già ordinate.',
    ],
    idea: 'Un heap tiene sempre pronto l\'estremo: inserire e togliere costa O(log n), guardarlo O(1).',
    template: [
      {
        titolo: 'I k elementi più grandi',
        codiceJava: java`// Min-heap di dimensione k: in cima c'è il più piccolo tra i migliori.
int[] iPiuGrandi(int[] nums, int k) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();
    for (int x : nums) {
        heap.offer(x);
        if (heap.size() > k) heap.poll(); // esce il peggiore
    }
    int[] risposta = new int[heap.size()];
    for (int i = risposta.length - 1; i >= 0; i--) {
        risposta[i] = heap.poll();
    }
    return risposta; // dal più grande al più piccolo
}`,
      },
      {
        titolo: 'Unire sorgenti ordinate',
        codiceJava: java`List<Integer> unisci(int[][] sorgenti) {
    // Ogni voce: {valore, sorgente, posizione}
    PriorityQueue<int[]> heap =
        new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
    for (int s = 0; s < sorgenti.length; s++) {
        if (sorgenti[s].length > 0) {
            heap.offer(new int[] {sorgenti[s][0], s, 0});
        }
    }
    List<Integer> risposta = new ArrayList<>();
    while (!heap.isEmpty()) {
        int[] voce = heap.poll();
        risposta.add(voce[0]);
        int s = voce[1], prossima = voce[2] + 1;
        if (prossima < sorgenti[s].length) {
            heap.offer(new int[] {sorgenti[s][prossima], s, prossima});
        }
    }
    return risposta;
}`,
      },
    ],
    consigliJava: [
      '`PriorityQueue` è un min-heap. Per il massimo: `new PriorityQueue<>(Collections.reverseOrder())`.',
      'Nei comparatori usa `Integer.compare(a, b)`: `a - b` va in overflow con valori grandi e negativi.',
      'Per i k più grandi serve un min-heap, per i k più piccoli un max-heap: in cima deve stare quello da scartare.',
      'Modificare un oggetto già nell\'heap non lo riordina: toglilo e reinseriscilo, oppure inserisci una nuova voce.',
      'L\'iteratore di `PriorityQueue` non segue l\'ordine. Per averlo ordinato usa `poll()`.',
    ],
  },
  {
    id: 'intervals',
    nome: 'Intervals',
    ordine: 9,
    segnali: [
      'L\'input è una lista di coppie inizio-fine.',
      'Devi unire, inserire o contare sovrapposizioni.',
      'Si parla di riunioni, prenotazioni o fasce orarie.',
    ],
    idea: 'Ordina per inizio, o per fine: da quel momento basta confrontare ogni intervallo con il precedente.',
    template: [
      {
        titolo: 'Ordinare e scorrere',
        codiceJava: java`// Tempo totale coperto da almeno un intervallo.
int copertura(int[][] intervalli) {
    Arrays.sort(intervalli, (a, b) -> Integer.compare(a[0], b[0]));
    int totale = 0, fine = Integer.MIN_VALUE;
    for (int[] v : intervalli) {
        if (v[0] > fine) {            // nessuna sovrapposizione
            totale += v[1] - v[0];
            fine = v[1];
        } else if (v[1] > fine) {     // si sovrappone e prosegue
            totale += v[1] - fine;
            fine = v[1];
        }
    }
    return totale;
}`,
      },
      {
        titolo: 'Eventi di inizio e fine',
        codiceJava: java`// Massimo numero di intervalli attivi nello stesso momento.
int massimoAttivi(int[][] intervalli) {
    int n = intervalli.length;
    int[] inizi = new int[n], fini = new int[n];
    for (int i = 0; i < n; i++) {
        inizi[i] = intervalli[i][0];
        fini[i] = intervalli[i][1];
    }
    Arrays.sort(inizi);
    Arrays.sort(fini);
    int attivi = 0, massimo = 0, f = 0;
    for (int inizio : inizi) {
        while (fini[f] <= inizio) { // chi finisce ora libera il posto
            attivi--;
            f++;
        }
        attivi++;
        massimo = Math.max(massimo, attivi);
    }
    return massimo;
}`,
      },
    ],
    consigliJava: [
      'Due intervalli si sovrappongono se `a[0] <= b[1] && b[0] <= a[1]`.',
      'Leggi bene il testo: se `[1,2]` e `[2,3]` si toccano, contano come sovrapposti? Da lì dipende `<` o `<=`.',
      'Per restituire una `List<int[]>` come matrice: `lista.toArray(new int[0][])`.',
      'Vuoi tenere più intervalli possibile? Ordina per fine. Vuoi unirli? Ordina per inizio.',
    ],
  },
  {
    id: 'backtracking',
    nome: 'Backtracking',
    ordine: 10,
    segnali: [
      'Devi restituire tutte le combinazioni, permutazioni o disposizioni.',
      'L\'input è piccolo, circa 20 elementi o meno.',
      'Costruisci la soluzione un pezzo alla volta e puoi accorgerti presto che è sbagliata.',
    ],
    idea: 'Scegli, scendi, annulla la scelta. Abbandona un ramo appena non può più portare a una soluzione.',
    template: [
      {
        titolo: 'Combinazioni con indice di partenza',
        codiceJava: java`// Tutte le combinazioni di k elementi. Funziona anche con valori ripetuti.
List<List<Integer>> combinazioni(int[] nums, int k) {
    Arrays.sort(nums); // serve per saltare i duplicati
    List<List<Integer>> risposta = new ArrayList<>();
    scendi(nums, k, 0, new ArrayList<>(), risposta);
    return risposta;
}

void scendi(int[] nums, int k, int da, List<Integer> scelti,
            List<List<Integer>> risposta) {
    if (scelti.size() == k) {
        risposta.add(new ArrayList<>(scelti)); // copia
        return;
    }
    for (int i = da; i < nums.length; i++) {
        if (i > da && nums[i] == nums[i - 1]) continue; // duplicato
        scelti.add(nums[i]);                      // scegli
        scendi(nums, k, i + 1, scelti, risposta); // scendi
        scelti.remove(scelti.size() - 1);         // annulla
    }
}`,
      },
      {
        titolo: 'Disposizioni con elementi usati',
        codiceJava: java`// Tutte le parole di lunghezza k con lettere diverse.
List<String> disposizioni(String lettere, int k) {
    List<String> risposta = new ArrayList<>();
    boolean[] usate = new boolean[lettere.length()];
    disponi(lettere, k, usate, new StringBuilder(), risposta);
    return risposta;
}

void disponi(String lettere, int k, boolean[] usate, StringBuilder parola,
             List<String> risposta) {
    if (parola.length() == k) {
        risposta.add(parola.toString());
        return;
    }
    for (int i = 0; i < lettere.length(); i++) {
        if (usate[i]) continue;
        usate[i] = true;
        parola.append(lettere.charAt(i));
        disponi(lettere, k, usate, parola, risposta);
        parola.setLength(parola.length() - 1);
        usate[i] = false;
    }
}`,
      },
    ],
    consigliJava: [
      'Aggiungi al risultato una copia: `new ArrayList<>(scelti)`. Altrimenti salvi sempre la stessa lista, che alla fine è vuota.',
      '`scelti.remove(scelti.size() - 1)` toglie per posizione. Con un `Integer` toglierebbe per valore.',
      'Se puoi riusare un elemento passa `i`, altrimenti `i + 1`.',
      'Con `StringBuilder` annulla con `setLength(length() - 1)`: concatenare `String` crea una copia a ogni passo.',
    ],
  },
  {
    id: 'tries',
    nome: 'Tries',
    ordine: 11,
    segnali: [
      'Fai molte ricerche per prefisso.',
      'Devi cercare tante parole insieme nello stesso testo o nella stessa griglia.',
      'Serve il completamento automatico.',
    ],
    idea: 'Le parole con lo stesso inizio condividono lo stesso percorso. Cercare costa quanto la lunghezza della parola, non quante parole ci sono.',
    template: [
      {
        titolo: 'Struttura di base',
        codiceJava: java`class Trie {
    static class Nodo {
        Nodo[] figli = new Nodo[26];
        boolean finale;
    }

    private final Nodo radice = new Nodo();

    void inserisci(String parola) {
        Nodo nodo = radice;
        for (char c : parola.toCharArray()) {
            int i = c - 'a';
            if (nodo.figli[i] == null) nodo.figli[i] = new Nodo();
            nodo = nodo.figli[i];
        }
        nodo.finale = true;
    }

    // Nodo raggiunto dal prefisso, oppure null.
    Nodo vai(String prefisso) {
        Nodo nodo = radice;
        for (char c : prefisso.toCharArray()) {
            nodo = nodo.figli[c - 'a'];
            if (nodo == null) return null;
        }
        return nodo;
    }
}`,
      },
      {
        titolo: 'Raccogliere le parole sotto un nodo',
        codiceJava: java`class Nodo {
    Map<Character, Nodo> figli = new TreeMap<>();
    boolean finale;
}

void raccogli(Nodo nodo, StringBuilder parola, List<String> risposta) {
    if (nodo.finale) risposta.add(parola.toString());
    for (Map.Entry<Character, Nodo> figlio : nodo.figli.entrySet()) {
        parola.append(figlio.getKey());
        raccogli(figlio.getValue(), parola, risposta);
        parola.setLength(parola.length() - 1);
    }
}`,
      },
    ],
    consigliJava: [
      'Con sole lettere minuscole usa `Nodo[26]`; con altri caratteri una `Map<Character, Nodo>`.',
      'Un prefisso presente non è per forza una parola: controlla `finale`.',
      'Salvando la parola intera nel nodo finale non devi ricostruirla durante la DFS.',
      'Dopo aver trovato una parola puoi azzerare il suo segno: eviti risposte doppie.',
    ],
  },
  {
    id: 'graphs',
    nome: 'Graphs',
    ordine: 12,
    segnali: [
      'Hai una griglia di celle vicine, collegamenti o dipendenze.',
      'Devi contare gruppi collegati o capire se un nodo è raggiungibile.',
      'Cerchi il minor numero di passi, e ogni passo costa uguale.',
    ],
    idea: 'Visita ogni nodo una volta sola. BFS per il minor numero di passi, DFS per esplorare, ordinamento topologico per le dipendenze.',
    template: [
      {
        titolo: 'BFS su griglia',
        codiceJava: java`// Passi minimi dall'angolo in alto a sinistra a quello in basso a destra.
// 1 = muro. Restituisce -1 se non si arriva.
int passiMinimi(int[][] griglia) {
    int righe = griglia.length, colonne = griglia[0].length;
    int[][] direzioni = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    boolean[][] visti = new boolean[righe][colonne];
    Queue<int[]> coda = new ArrayDeque<>();
    if (griglia[0][0] == 0) {
        coda.offer(new int[] {0, 0});
        visti[0][0] = true;
    }
    for (int passi = 0; !coda.isEmpty(); passi++) {
        for (int n = coda.size(); n > 0; n--) { // un livello alla volta
            int[] cella = coda.poll();
            int riga = cella[0], colonna = cella[1];
            if (riga == righe - 1 && colonna == colonne - 1) return passi;
            for (int[] d : direzioni) {
                int r = riga + d[0], c = colonna + d[1];
                if (r < 0 || r == righe || c < 0 || c == colonne) continue;
                if (griglia[r][c] == 1 || visti[r][c]) continue;
                visti[r][c] = true; // segna quando inserisci
                coda.offer(new int[] {r, c});
            }
        }
    }
    return -1;
}`,
      },
      {
        titolo: 'Ordinamento topologico',
        codiceJava: java`// Ogni arco {a, b} dice che a viene prima di b.
// Lista vuota se c'è un ciclo.
List<Integer> ordine(int n, int[][] archi) {
    List<List<Integer>> vicini = new ArrayList<>();
    for (int i = 0; i < n; i++) vicini.add(new ArrayList<>());
    int[] entranti = new int[n];
    for (int[] e : archi) {
        vicini.get(e[0]).add(e[1]);
        entranti[e[1]]++;
    }
    Queue<Integer> pronti = new ArrayDeque<>();
    for (int i = 0; i < n; i++) if (entranti[i] == 0) pronti.offer(i);
    List<Integer> risposta = new ArrayList<>();
    while (!pronti.isEmpty()) {
        int nodo = pronti.poll();
        risposta.add(nodo);
        for (int v : vicini.get(nodo)) {
            if (--entranti[v] == 0) pronti.offer(v);
        }
    }
    return risposta.size() == n ? risposta : List.of();
}`,
      },
      {
        titolo: 'Union-Find',
        codiceJava: java`class UnionFind {
    private final int[] padre, taglia;
    int componenti;

    UnionFind(int n) {
        padre = new int[n];
        taglia = new int[n];
        componenti = n;
        for (int i = 0; i < n; i++) {
            padre[i] = i;
            taglia[i] = 1;
        }
    }

    int trova(int x) {
        while (padre[x] != x) {
            padre[x] = padre[padre[x]]; // accorcia il percorso
            x = padre[x];
        }
        return x;
    }

    // false se i due nodi erano già collegati
    boolean unisci(int a, int b) {
        int ra = trova(a), rb = trova(b);
        if (ra == rb) return false;
        if (taglia[ra] < taglia[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        padre[rb] = ra;
        taglia[ra] += taglia[rb];
        componenti--;
        return true;
    }
}`,
      },
    ],
    consigliJava: [
      'Segna un nodo come visitato quando lo inserisci nella coda, non quando lo estrai: altrimenti entra più volte.',
      'Una DFS ricorsiva su griglie grandi può dare `StackOverflowError`: in quel caso usa una BFS.',
      'Per usare una cella come chiave codificala in un numero: `r * colonne + c`.',
      'Più punti di partenza? Inseriscili tutti nella coda prima di iniziare: è una sola BFS.',
      'Nei grafi non orientati aggiungi l\'arco in entrambe le liste.',
    ],
  },
  {
    id: 'advanced-graphs',
    nome: 'Advanced Graphs',
    ordine: 13,
    segnali: [
      'Gli archi hanno costi diversi e cerchi il percorso minimo.',
      'Devi collegare tutti i nodi spendendo il meno possibile.',
      'C\'è un limite al numero di archi, oppure devi usarli tutti una volta.',
    ],
    idea: 'Estendi sempre il nodo raggiungibile con il costo minore: con pesi non negativi quella distanza è già definitiva.',
    template: [
      {
        titolo: 'Dijkstra',
        codiceJava: java`// Distanze minime da un nodo. archi: {da, a, peso}, pesi non negativi.
int[] dijkstra(int n, int[][] archi, int partenza) {
    List<List<int[]>> vicini = new ArrayList<>();
    for (int i = 0; i < n; i++) vicini.add(new ArrayList<>());
    for (int[] e : archi) vicini.get(e[0]).add(new int[] {e[1], e[2]});

    int[] distanza = new int[n];
    Arrays.fill(distanza, Integer.MAX_VALUE);
    distanza[partenza] = 0;
    PriorityQueue<int[]> heap =
        new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
    heap.offer(new int[] {partenza, 0});
    while (!heap.isEmpty()) {
        int[] voce = heap.poll();
        int nodo = voce[0];
        if (voce[1] > distanza[nodo]) continue; // voce superata
        for (int[] v : vicini.get(nodo)) {
            int nuova = distanza[nodo] + v[1];
            if (nuova < distanza[v[0]]) {
                distanza[v[0]] = nuova;
                heap.offer(new int[] {v[0], nuova});
            }
        }
    }
    return distanza;
}`,
      },
      {
        titolo: 'Bellman-Ford con numero massimo di archi',
        codiceJava: java`// Costo minimo usando al massimo maxArchi archi, oppure -1.
int costoMinimo(int n, int[][] archi, int da, int a, int maxArchi) {
    int[] costo = new int[n];
    Arrays.fill(costo, Integer.MAX_VALUE);
    costo[da] = 0;
    for (int giro = 0; giro < maxArchi; giro++) {
        int[] prossimo = costo.clone(); // un solo arco in più per giro
        for (int[] e : archi) {
            if (costo[e[0]] == Integer.MAX_VALUE) continue;
            prossimo[e[1]] = Math.min(prossimo[e[1]], costo[e[0]] + e[2]);
        }
        costo = prossimo;
    }
    return costo[a] == Integer.MAX_VALUE ? -1 : costo[a];
}`,
      },
      {
        titolo: 'Prim su grafo completo',
        codiceJava: java`// Costo minimo per collegare tutti i nodi, data la matrice dei costi.
int prim(int[][] costo) {
    int n = costo.length, totale = 0;
    int[] minimo = new int[n];
    Arrays.fill(minimo, Integer.MAX_VALUE);
    minimo[0] = 0;
    boolean[] dentro = new boolean[n];
    for (int k = 0; k < n; k++) {
        int scelto = -1;
        for (int i = 0; i < n; i++) {
            if (dentro[i]) continue;
            if (scelto == -1 || minimo[i] < minimo[scelto]) scelto = i;
        }
        dentro[scelto] = true;
        totale += minimo[scelto];
        for (int i = 0; i < n; i++) {
            minimo[i] = Math.min(minimo[i], costo[scelto][i]);
        }
    }
    return totale;
}`,
      },
    ],
    consigliJava: [
      'Non sommare nulla a `Integer.MAX_VALUE`: diventa negativo. Salta prima i nodi non raggiunti.',
      '`PriorityQueue` non aggiorna le priorità: inserisci una nuova voce e scarta quelle vecchie quando le estrai.',
      'Dijkstra non funziona con pesi negativi. In quel caso serve Bellman-Ford.',
      'Se conta il massimo lungo il percorso e non la somma, cambia solo il calcolo: `Math.max(distanza, peso)`.',
    ],
  },
  {
    id: 'dp-1d',
    nome: '1-D Dynamic Programming',
    ordine: 14,
    segnali: [
      'Ti chiedono in quanti modi, il costo minimo o massimo, o se è possibile.',
      'A ogni passo fai una scelta e ciò che resta è lo stesso problema, più piccolo.',
      'La ricorsione semplice ricalcola più volte gli stessi casi.',
    ],
    idea: 'Definisci a parole cosa vale `dp[i]`. Poi scrivi come si ottiene dai casi più piccoli.',
    template: [
      {
        titolo: 'Ricorsione con memo',
        codiceJava: java`// Modi di ottenere n sommando 1, 3 e 4, contando l'ordine.
// La prima chiamata passa new Integer[n + 1].
int modi(int n, Integer[] memo) {
    if (n == 0) return 1;
    if (n < 0) return 0;
    if (memo[n] != null) return memo[n];
    memo[n] = modi(n - 1, memo) + modi(n - 3, memo) + modi(n - 4, memo);
    return memo[n];
}`,
      },
      {
        titolo: 'Dal basso con due variabili',
        codiceJava: java`// Vale quando dp[i] dipende solo dai due casi precedenti.
// Qui: massima somma di elementi non adiacenti.
int nonAdiacenti(int[] nums) {
    int dueFa = 0, unoFa = 0;
    for (int x : nums) {
        int adesso = Math.max(unoFa, dueFa + x); // salta oppure prendi
        dueFa = unoFa;
        unoFa = adesso;
    }
    return unoFa;
}`,
      },
      {
        titolo: 'Zaino su una riga',
        codiceJava: java`// Valore massimo entro la capacità.
// Ogni oggetto si usa al massimo una volta.
int zaino(int[] pesi, int[] valori, int capacita) {
    int[] dp = new int[capacita + 1];
    for (int i = 0; i < pesi.length; i++) {
        // al contrario, così l'oggetto conta una volta sola
        for (int c = capacita; c >= pesi[i]; c--) {
            dp[c] = Math.max(dp[c], dp[c - pesi[i]] + valori[i]);
        }
    }
    return dp[capacita];
}`,
      },
    ],
    consigliJava: [
      'Parti dalla ricorsione con memo; passa alla versione dal basso solo quando la prima funziona.',
      'Nel memo usa `Integer[]`, così `null` significa "non calcolato". Con `int[]` lo zero è ambiguo.',
      'Zaino: capacità al contrario se ogni oggetto si usa una volta, in avanti se si può riusare.',
      'Per i minimi riempi con un valore grande ma sicuro, per esempio `importo + 1`, non con `Integer.MAX_VALUE`.',
    ],
  },
  {
    id: 'dp-2d',
    nome: '2-D Dynamic Programming',
    ordine: 15,
    segnali: [
      'Confronti due stringhe o due sequenze.',
      'Ti muovi su una griglia.',
      'Per descrivere la situazione servono due indici, per esempio posizione e quantità rimasta.',
    ],
    idea: 'Come in una dimensione, ma lo stato ha due indici: `dp[i][j]` risponde per i primi i elementi di uno e i primi j dell\'altro.',
    template: [
      {
        titolo: 'Tabella su due sequenze',
        codiceJava: java`// Lunghezza della sottostringa comune più lunga.
int comune(String a, String b) {
    // La riga e la colonna 0 rappresentano la stringa vuota.
    int[][] dp = new int[a.length() + 1][b.length() + 1];
    int migliore = 0;
    for (int i = 1; i <= a.length(); i++) {
        for (int j = 1; j <= b.length(); j++) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                dp[i][j] = dp[i - 1][j - 1] + 1;
                migliore = Math.max(migliore, dp[i][j]);
            }
        }
    }
    return migliore;
}`,
      },
      {
        titolo: 'Griglia con una sola riga',
        codiceJava: java`// Costo minimo dall'alto a sinistra al basso a destra.
// Ci si muove solo a destra e in basso.
int costoGriglia(int[][] costo) {
    int[] dp = new int[costo[0].length];
    for (int r = 0; r < costo.length; r++) {
        for (int c = 0; c < dp.length; c++) {
            if (r == 0 && c == 0) dp[c] = 0;
            else if (r == 0) dp[c] = dp[c - 1];
            else if (c > 0) dp[c] = Math.min(dp[c], dp[c - 1]); // sopra, sx
            dp[c] += costo[r][c];
        }
    }
    return dp[dp.length - 1];
}`,
      },
      {
        titolo: 'DP su intervalli',
        codiceJava: java`// Lunghezza della sottosequenza palindroma più lunga.
int palindroma(String s) {
    int n = s.length();
    int[][] dp = new int[n][n]; // dp[i][j] = risposta per s da i a j
    for (int i = n - 1; i >= 0; i--) { // prima gli intervalli più corti
        dp[i][i] = 1;
        for (int j = i + 1; j < n; j++) {
            dp[i][j] = s.charAt(i) == s.charAt(j)
                ? dp[i + 1][j - 1] + 2
                : Math.max(dp[i + 1][j], dp[i][j - 1]);
        }
    }
    return dp[0][n - 1];
}`,
      },
    ],
    consigliJava: [
      'Crea la tabella con `[n + 1][m + 1]`: la riga e la colonna zero rappresentano la sequenza vuota. Ricorda `charAt(i - 1)`.',
      'Prima scrivi la tabella intera, poi riducila a una riga. Per la diagonale salva il vecchio valore prima di sovrascriverlo.',
      'Controlla l\'ordine dei cicli: ogni cella deve leggere solo celle già calcolate.',
      'Su una matrice con più direzioni conviene la DFS con memo: l\'ordine giusto lo trova la ricorsione.',
    ],
  },
  {
    id: 'greedy',
    nome: 'Greedy',
    ordine: 16,
    segnali: [
      'A ogni passo c\'è una scelta che non peggiora mai il futuro.',
      'Cerchi un massimo, un minimo o se è possibile, e basta scorrere i dati una volta.',
      'La DP funzionerebbe, ma controlla scelte che non servono mai.',
    ],
    idea: 'Fai la scelta migliore adesso e non tornare indietro. Prima convinciti che nessuna alternativa può battere quella scelta.',
    template: [
      {
        titolo: 'Portata massima',
        codiceJava: java`// Rubinetti che coprono da i - raggio[i] a i + raggio[i].
// Numero minimo per bagnare da 0 a n, oppure -1.
int rubinettiMinimi(int n, int[] raggio) {
    int[] arrivo = new int[n + 1]; // per ogni inizio, la fine più lontana
    for (int i = 0; i <= n; i++) {
        int da = Math.max(0, i - raggio[i]);
        arrivo[da] = Math.max(arrivo[da], Math.min(n, i + raggio[i]));
    }
    int aperti = 0, coperto = 0, lontano = 0;
    for (int i = 0; i < n; i++) {
        lontano = Math.max(lontano, arrivo[i]);
        if (i == coperto) { // qui serve un altro rubinetto
            if (lontano <= i) return -1;
            aperti++;
            coperto = lontano;
        }
    }
    return aperti;
}`,
      },
      {
        titolo: 'Ordinare e accoppiare',
        codiceJava: java`// Quanti bambini accontenti, se ognuno vuole un biscotto
// grande almeno quanto la sua fame.
int accontentati(int[] fame, int[] biscotti) {
    Arrays.sort(fame);
    Arrays.sort(biscotti);
    int bambino = 0;
    for (int b = 0; b < biscotti.length && bambino < fame.length; b++) {
        if (biscotti[b] >= fame[bambino]) bambino++; // il più piccolo
    }
    return bambino;
}`,
      },
    ],
    consigliJava: [
      'Prima di scrivere cerca un controesempio di 3 o 4 elementi. Se lo trovi, serve la DP.',
      'Spesso il primo passo è ordinare: chiediti per quale criterio.',
      'Per ordinare un `int[]` al contrario serve `Integer[]` con `Collections.reverseOrder()`, oppure scorri da destra.',
      'Nel colloquio spiega perché la scelta è sicura: è la parte che valutano di più.',
    ],
  },
  {
    id: 'math-geometry',
    nome: 'Math & Geometry',
    ordine: 17,
    segnali: [
      'Devi ruotare, trasporre o percorrere una matrice in un ordine particolare.',
      'Lavori con le cifre di un numero, potenze o divisori.',
      'I numeri sono troppo grandi per `int` e `long`.',
    ],
    idea: 'Cerca una proprietà che sostituisca la simulazione passo per passo, poi cura i bordi e l\'overflow.',
    template: [
      {
        titolo: 'Potenza rapida con modulo',
        codiceJava: java`long potenza(long base, long esponente, long modulo) {
    long risultato = 1;
    base %= modulo;
    while (esponente > 0) {
        if ((esponente & 1) == 1) risultato = risultato * base % modulo;
        base = base * base % modulo;
        esponente >>= 1;
    }
    return risultato;
}`,
      },
      {
        titolo: 'Trasporre una matrice quadrata',
        codiceJava: java`void trasponi(int[][] m) {
    for (int r = 0; r < m.length; r++) {
        for (int c = r + 1; c < m.length; c++) { // solo sopra la diagonale
            int t = m[r][c];
            m[r][c] = m[c][r];
            m[c][r] = t;
        }
    }
}`,
      },
      {
        titolo: 'Cifre e massimo comun divisore',
        codiceJava: java`int sommaCifre(int n) {
    int somma = 0;
    while (n > 0) {
        somma += n % 10; // ultima cifra
        n /= 10;         // la toglie
    }
    return somma;
}

int mcd(int a, int b) {
    return b == 0 ? a : mcd(b, a % b);
}`,
      },
    ],
    consigliJava: [
      'Il resto di un numero negativo è negativo: `-7 % 3` vale -1. Usa `Math.floorMod(-7, 3)` per avere 2.',
      '`Math.abs(Integer.MIN_VALUE)` resta negativo: passa a `long` prima di cambiare segno.',
      'Moltiplica in `long` prima dell\'overflow: `(long) a * b`, non `(long) (a * b)`.',
      'Nelle matrici non quadrate controlla i bordi dopo ogni lato, altrimenti ripeti una riga o una colonna.',
    ],
  },
  {
    id: 'bit-manipulation',
    nome: 'Bit Manipulation',
    ordine: 18,
    segnali: [
      'È richiesto spazio O(1) dove useresti un insieme.',
      'Gli elementi compaiono in coppia, tranne uno.',
      'Si parla di bit, potenze di due, o somme senza usare +.',
    ],
    idea: 'XOR annulla le coppie, AND legge o spegne un bit, OR lo accende, gli spostamenti moltiplicano o dividono per due.',
    template: [
      {
        titolo: 'Operazioni su un bit',
        codiceJava: java`boolean acceso(int n, int i) { return ((n >> i) & 1) == 1; }

int accendi(int n, int i) { return n | (1 << i); }

int spegni(int n, int i) { return n & ~(1 << i); }

int inverti(int n, int i) { return n ^ (1 << i); }

boolean potenzaDiDue(int n) { return n > 0 && (n & (n - 1)) == 0; }`,
      },
      {
        titolo: 'I due elementi senza coppia',
        codiceJava: java`// Tutti gli altri compaiono due volte.
int[] senzaCoppia(int[] nums) {
    int xor = 0;
    for (int x : nums) xor ^= x;  // resta a ^ b
    int bit = xor & -xor;         // un bit in cui a e b sono diversi
    int a = 0;
    for (int x : nums) {
        if ((x & bit) != 0) a ^= x;
    }
    return new int[] {a, xor ^ a};
}`,
      },
      {
        titolo: 'Tutti i sottoinsiemi con una maschera',
        codiceJava: java`// Quanti sottoinsiemi hanno la somma richiesta.
int sottoinsiemi(int[] nums, int obiettivo) {
    int trovati = 0;
    for (int maschera = 0; maschera < (1 << nums.length); maschera++) {
        int somma = 0;
        for (int i = 0; i < nums.length; i++) {
            if ((maschera & (1 << i)) != 0) somma += nums[i];
        }
        if (somma == obiettivo) trovati++;
    }
    return trovati;
}`,
      },
    ],
    consigliJava: [
      'Metti sempre le parentesi: in Java `==` viene prima di `&`, quindi `n & 1 == 1` non compila.',
      '`>>` conserva il segno, `>>>` inserisce zeri. Per scorrere i 32 bit di un numero negativo usa `>>>`.',
      'Per spostamenti oltre 31 scrivi `1L << i`: `1 << 32` vale 1.',
      '`Integer.bitCount(n)` conta i bit accesi. In un colloquio sappi anche riscriverlo.',
    ],
  },
]
