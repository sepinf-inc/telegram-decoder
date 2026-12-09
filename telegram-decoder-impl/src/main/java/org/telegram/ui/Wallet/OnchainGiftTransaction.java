package org.telegram.ui.Wallet;

import org.telegram.tgnet.tl.TL_wallet;

/**
 * Stub of upstream OnchainGiftTransaction, keeping only counterpartyOf, used when deserializing
 * walletTransactionPeerOnchainGift. UI code removed.
 */
public final class OnchainGiftTransaction {
    private OnchainGiftTransaction() {
    }

    /** The other side of an offer (walletTransactionPeerOnchainGift has none). */
    public static String counterpartyOf(TL_wallet.WalletOnchainGiftAction action) {
        if (action instanceof TL_wallet.walletOnchainGiftActionOfferCreate) return ((TL_wallet.walletOnchainGiftActionOfferCreate) action).counterparty_address;
        if (action instanceof TL_wallet.walletOnchainGiftActionOfferAccept) return ((TL_wallet.walletOnchainGiftActionOfferAccept) action).counterparty_address;
        if (action instanceof TL_wallet.walletOnchainGiftActionOfferCancel) return ((TL_wallet.walletOnchainGiftActionOfferCancel) action).counterparty_address;
        if (action instanceof TL_wallet.walletOnchainGiftActionOfferDecline) return ((TL_wallet.walletOnchainGiftActionOfferDecline) action).counterparty_address;
        if (action instanceof TL_wallet.walletOnchainGiftActionOfferExpire) return ((TL_wallet.walletOnchainGiftActionOfferExpire) action).counterparty_address;
        return null;
    }
}
