package telegramdecoder;

import java.util.Date;

import dpf.ap.gpinf.interfacetelegram.ReactionData;

final class Reaction implements ReactionData {

    private final String emoji;
    private final long customEmojiId;
    private final boolean paid;
    private final int count;
    private final long peerId;
    private final Date date;
    private final boolean fromMe;

    Reaction(String emoji, long customEmojiId, boolean paid, int count, long peerId, Date date, boolean fromMe) {
        this.emoji = emoji;
        this.customEmojiId = customEmojiId;
        this.paid = paid;
        this.count = count;
        this.peerId = peerId;
        this.date = date;
        this.fromMe = fromMe;
    }

    @Override
    public String getEmoji() {
        return emoji;
    }

    @Override
    public long getCustomEmojiId() {
        return customEmojiId;
    }

    @Override
    public boolean isPaid() {
        return paid;
    }

    @Override
    public int getCount() {
        return count;
    }

    @Override
    public long getPeerId() {
        return peerId;
    }

    @Override
    public Date getDate() {
        return date;
    }

    @Override
    public boolean isFromMe() {
        return fromMe;
    }
}
