package dpf.ap.gpinf.interfacetelegram;

/** Message (or story) a message replies to. */
public interface ReplyData {

    /** Id of the replied message, or 0 (e.g. reply to a story). */
    public long getMessageId();

    /**
     * Chat of the replied message when it is not the chat of the reply: user id (positive), minus chat/channel id
     * (negative). 0 when it is the same chat.
     */
    public long getPeerId();

    /** Quoted part of the replied message, or null when the whole message is replied. */
    public String getQuoteText();

    /** Id of the replied story, or 0. */
    public long getStoryId();
}
