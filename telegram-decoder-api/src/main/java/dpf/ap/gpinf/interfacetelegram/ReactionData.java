package dpf.ap.gpinf.interfacetelegram;

import java.util.Date;

/**
 * A reaction to a message. It is either a reaction of a known peer (from the list of recent reactions or
 * of paid reaction senders) or the remaining count of a reaction, whose peers are not stored in the message.
 */
public interface ReactionData {

    /** Unicode emoji, or null for custom emoji and paid reactions. */
    public String getEmoji();

    /** Document id of a custom emoji reaction, or 0. */
    public long getCustomEmojiId();

    /** Paid (Telegram Stars) reaction. */
    public boolean isPaid();

    /** Number of reactions (or stars) this entry stands for. */
    public int getCount();

    /** Who reacted: user id (positive), minus chat/channel id (negative), or 0 when unknown. */
    public long getPeerId();

    /** When the peer reacted, or null when unknown. */
    public Date getDate();

    /** Reaction chosen by the account owner. */
    public boolean isFromMe();
}
