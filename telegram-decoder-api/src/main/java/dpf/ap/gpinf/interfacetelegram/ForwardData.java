package dpf.ap.gpinf.interfacetelegram;

import java.util.Date;

/** Origin of a forwarded message. */
public interface ForwardData {

    /** Original sender: user id (positive), minus chat/channel id (negative), or 0 when hidden or unknown. */
    public long getFromId();

    /** Name of the original sender when the account is hidden or the message was imported, or null. */
    public String getFromName();

    /** Signature of the author of a channel post, or null. */
    public String getPostAuthor();

    /** Date of the original message, or null when unknown. */
    public Date getDate();
}
