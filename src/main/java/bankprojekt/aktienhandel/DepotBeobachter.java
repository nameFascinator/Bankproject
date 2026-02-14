package bankprojekt.aktienhandel;

import java.util.Map;

public interface DepotBeobachter {
    /**
     * Benachrichtigt den DepotBeobachter, dass das Depot geaendert wurde.
     * @param konto das Konto, dessen Depot geaendert wurde
     * @param neuesDepot das neue Depot
     */
    void depotWurdeGeaendert(Aktienkonto konto, Map<String, Integer> neuesDepot);
}
