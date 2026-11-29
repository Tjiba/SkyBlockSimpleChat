package com.simplechat;

import com.simplechat.engine.Channel;

/** Canal d'origine, indépendant du texte et des préfixes affichés. */
public interface IHscMessage {
    Channel hsc$getChannel();
    void hsc$setChannel(Channel channel);

    /** Texte nettoyé de la ligne, calculé une seule fois : le filtre d'onglet et la recherche le
     *  relisent à chaque frappe, sur tout l'historique. null tant qu'il n'a pas servi. */
    String hsc$getClean();
    void hsc$setClean(String clean);
}
