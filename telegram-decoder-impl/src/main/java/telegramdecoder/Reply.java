package telegramdecoder;

import dpf.ap.gpinf.interfacetelegram.ReplyData;

final class Reply implements ReplyData {

    private final long messageId;
    private final long peerId;
    private final String quoteText;
    private final long storyId;

    Reply(long messageId, long peerId, String quoteText, long storyId) {
        this.messageId = messageId;
        this.peerId = peerId;
        this.quoteText = quoteText;
        this.storyId = storyId;
    }

    @Override
    public long getMessageId() {
        return messageId;
    }

    @Override
    public long getPeerId() {
        return peerId;
    }

    @Override
    public String getQuoteText() {
        return quoteText;
    }

    @Override
    public long getStoryId() {
        return storyId;
    }
}
