# Guida alla Personalizzazione Grafica (`README_GRAFICA.md`)

L'applicazione Android **AlphaCount Mensa** è progettata per permetterti di sostituire icone, logo, pulsanti e sfondo **senza modificare alcuna riga di codice Kotlin o XML**.

---

## 1. Percorso Esatto della Cartella Asset

Tutti i file grafici personalizzabili si trovano in un'unica cartella dedicata:

```text
app/src/main/assets/custom_ui/
```

Percorso completo nel repository:
`AlphaCount/app/src/main/assets/custom_ui/`

### Perché `assets/custom_ui/` invece di `res/drawable-nodpi/`?
- **Nessun errore di compilazione:** sostituire o rimuovere temporaneamente un file non rompe mai la generazione di `R.drawable` né il compilatore risorse `aapt2`.
- **Colori originali preservati al 100%:** le immagini vengono renderizzate con `Image` senza filtri monocromatici forzati (`tint`), quindi puoi usare PNG multicolore, sfumature, badge illustrati e trasparenze alpha.
- **Fallback automatico anti-crash:** se un file mancasse o fosse completamente trasparente, l'interfaccia mostra automaticamente un'icona vettoriale Material pulita di riserva.

---

## 2. Tabella File Pre-cablati e Dimensioni Consigliate

Mantieni **esattamente** i nomi file elencati qui sotto (tutto minuscolo, estensione `.png`, consigliato PNG a 32-bit con canale Alpha / sfondo trasparente):

| Nome file esatto | Dove appare nell'App | Dimensione consigliata (px) | Rapporto | Note di design |
| :--- | :--- | :--- | :--- | :--- |
| `ui_app_logo.png` | Intestazione della schermata **Registra** accanto al titolo | `256 x 256` px (o `512 x 512` px) | `1:1` | Sfondo trasparente consigliato. Visibile a `48dp`. |
| `ui_bg_main.png` | Sfondo globale dietro tutte le schermate | `1080 x 1920` px (o `1080 x 2400` px) | `9:16` (ritaglio `Crop`) | **Trasparente di default.** Appena lo sostituisci con un PNG non vuoto, appare automaticamente su tutta l'app. Usa toni chiari/tenui per mantenere alto il contrasto delle card. |
| `ui_btn_uomo.png` | Pulsante grande One-Tap **Uomo** | `192 x 192` px (o `256 x 256` px) | `1:1` | Sfondo pulsante blu (`#155EEF`). Usa grafica bianca/chiara o badge a colori con bordo netto. |
| `ui_btn_donna.png` | Pulsante grande One-Tap **Donna** | `192 x 192` px (o `256 x 256` px) | `1:1` | Sfondo pulsante magenta (`#C11574`). Usa grafica bianca/chiara o badge a colori. |
| `ui_btn_altro.png` | Pulsante grande One-Tap **Altro** | `192 x 192` px (o `256 x 256` px) | `1:1` | Sfondo pulsante verde ottanio (`#0E7060`). Usa grafica bianca/chiara o badge a colori. |
| `ui_btn_bis.png` | Pulsante rapido dedicato **+1 Bis** | `192 x 192` px (o `256 x 256` px) | `1:1` | Sfondo pulsante ambra scuro (`#B54708`). Visibile a `34dp` a fianco del testo `+1 Bis`. |
| `ui_ic_export_csv.png` | Pulsante **Esporta CSV (Salva file)** in *Statistiche* | `128 x 128` px (o `192 x 192` px) | `1:1` | Sfondo pulsante blu navy (`#0F2942`). Visibile a `28dp`. |
| `ui_ic_delivered.png` | Riga pasto **Consegnato** nella schermata *Coda* | `128 x 128` px (o `192 x 192` px) | `1:1` | Mostrato al posto della checkbox quando un pasto è stato consegnato (`34dp`). |

---

## 3. Procedura Rapida per Sostituire la Grafica

1. Prepara la tua nuova immagine in formato **PNG** (preferibilmente con sfondo trasparente, tranne `ui_bg_main.png` che può essere opaco o semi-trasparente).
2. Rinominala usando **esattamente** uno degli 8 nomi della tabella sopra (es. `ui_btn_bis.png`).
3. Copia il file dentro `app/src/main/assets/custom_ui/` sovrascrivendo il placeholder esistente.
4. In **Android Studio**, premi **Run ▶** (oppure `Build -> Make Project` / `Build APK`): la nuova grafica viene impacchettata nell'APK e caricata automaticamente all'avvio dell'app.

### Come disattivare di nuovo lo sfondo personalizzato (`ui_bg_main.png`)
Se dopo aver provato uno sfondo vuoi tornare allo sfondo pulito ad alto contrasto predefinito (`#F5F7FA`), ti basta:
- sostituire `ui_bg_main.png` con un qualsiasi PNG completamente trasparente, **oppure**
- eliminare `ui_bg_main.png` dalla cartella `app/src/main/assets/custom_ui/` (l'app gestisce l'assenza del file in automatico senza errori).
