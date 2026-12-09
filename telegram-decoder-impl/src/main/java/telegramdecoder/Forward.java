package telegramdecoder;

import java.util.Date;

import dpf.ap.gpinf.interfacetelegram.ForwardData;

final class Forward implements ForwardData {

    private final long fromId;
    private final String fromName;
    private final String postAuthor;
    private final Date date;

    Forward(long fromId, String fromName, String postAuthor, Date date) {
        this.fromId = fromId;
        this.fromName = fromName;
        this.postAuthor = postAuthor;
        this.date = date;
    }

    @Override
    public long getFromId() {
        return fromId;
    }

    @Override
    public String getFromName() {
        return fromName;
    }

    @Override
    public String getPostAuthor() {
        return postAuthor;
    }

    @Override
    public Date getDate() {
        return date;
    }
}
