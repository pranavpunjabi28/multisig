package com.pranav.multisig.service.bitcoin;

import java.util.List;

/**
 * Abstraction over a blockchain indexer.
 * Phase 1: interface only.
 * Phase 2: implement with ElectrsQueryService (Electrum protocol, no address registration needed).
 * Fallback: BitcoindRpcQueryService for local dev without electrs.
 */
public interface BlockchainQueryService {

    List<Utxo> getUtxos(String address);

    String broadcastTransaction(String rawHex);

    TransactionDetail getTransaction(String txid);

    record Utxo(String txid, int vout, long valueSat, int confirmations) {}

    record TransactionDetail(String txid, String rawHex, int confirmations, Long blockHeight) {}
}
