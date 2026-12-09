/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package telegramdecoder;


import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.TLRPC.DocumentAttribute;
import org.telegram.tgnet.TLRPC.MessageExtendedMedia;

import dpf.ap.gpinf.interfacetelegram.ContactInterface;
import dpf.ap.gpinf.interfacetelegram.DecoderTelegramInterface;
import dpf.ap.gpinf.interfacetelegram.ForwardData;
import dpf.ap.gpinf.interfacetelegram.MessageInterface;
import dpf.ap.gpinf.interfacetelegram.PhotoData;
import dpf.ap.gpinf.interfacetelegram.ReactionData;
import dpf.ap.gpinf.interfacetelegram.ReplyData;

/**
 *
 * @author ADMHauck
 */
public class DecoderTelegram implements DecoderTelegramInterface{
    
    TLRPC.Message m=null;
    TLRPC.User u=null;
    TLRPC.Chat c=null;
    TLRPC.ChatFull cf=null;
    @Override
    public void setDecoderData(byte[] data, int TYPE) {
        m = null;
        u = null;
        c = null;
        cf = null;
        if (TYPE == MESSAGE) {
            m = decode(data, TLRPC.Message::TLdeserialize);
        } else if (TYPE == USER) {
            u = decode(data, TLRPC.User::TLdeserialize);
        } else if (TYPE == CHAT) {
            c = decode(data, TLRPC.Chat::TLdeserialize);
            cf = decode(data, TLRPC.ChatFull::TLdeserialize);
        }
    }

    @FunctionalInterface
    private interface TLDecoder<T> {
        T decode(SerializedData stream, int constructor, boolean exception);
    }

    /**
     * Decodes a TL object in strict mode. Returns null when the data is not fully understood (unknown
     * constructor, e.g. from an app layer newer than this decoder, invalid vector size or read past the end),
     * instead of returning an object whose fields were read from misaligned positions.
     */
    private static <T> T decode(byte[] data, TLDecoder<T> decoder) {
        if (data == null || data.length < 4) {
            return null;
        }
        final StrictSerializedData stream = new StrictSerializedData(data);
        try {
            return decoder.decode(stream, stream.readInt32(true), true);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public void getUserData(ContactInterface user)  {
        if(user!=null && u!=null){
            user.setUsername(u.username);
            user.setId(u.id);
            user.setName(u.first_name);
            user.setLastName(u.last_name);
            user.setPhone(u.phone);
        }else{
            System.err.println("Erro ao carregar usuario");
        }
    }

    @Override
    public long getRemetenteId() {
        if (m == null) {
            return 0;
        }

        if (m.from_id != null) {
            if (m.from_id.user_id != 0) {
                return m.from_id.user_id;
            }
            if (m.from_id.chat_id != 0) {
                return m.from_id.chat_id;
            }
            if (m.from_id.channel_id != 0) {
                return m.from_id.channel_id;
            }
        }

        if (m instanceof TLRPC.TL_message) {
            TLRPC.TL_message tl_m = (TLRPC.TL_message) m;
            if (tl_m.via_bot_id != 0) {
                return tl_m.via_bot_id;
            }
        }

        return 0;
    }
    private void updateThumb(MessageInterface message, byte[] new_thumb) {
        if (new_thumb == null)
            return;
        byte decoded[] = Util.decodeThumb(new_thumb);
        if (message.getThumb() == null || message.getThumb().length < decoded.length) {
            message.setThumb(decoded);
        }
    }

    @Override
    public void getMessageData(MessageInterface message) {
       
        if(message==null)
            return;
        if (m!=null) {
            
            message.setFromMe(m.out);
            message.setData(m.message);
            
            if(m.action!=null) {
                    message.setType(m.action.getClass().getSimpleName());
                    
                    if(m.action.call_id!=0) {
                        message.setType(message.getType()+":"+m.action.duration);
                    }
                    if(m.action instanceof TLRPC.TL_messageActionSetMessagesTTL){
                        TLRPC.TL_messageActionSetMessagesTTL aux=(TLRPC.TL_messageActionSetMessagesTTL)m.action;
                        message.setType(message.getType()+": "+aux.period + "s");
                    }
                    if(m.action instanceof TLRPC.TL_messageActionTTLChange) {
                        message.setType(message.getType()+": "+m.action.ttl + "s");
                    }
                   
                    if(m.action instanceof TLRPC.TL_messageActionChatEditTitle) {   	                        		
                        message.setType(message.getType()+":"+m.action.title);
                    }
                    if(m.action instanceof TLRPC.TL_messageActionChatAddUser ){
                        if(m.action.users!=null){
                            String ids="";
                            boolean first=true;
                            for(long id:m.action.users){
                                if(first){
                                    ids+="Ids ";
                                    first=false;
                                }else{
                                    ids+=", ";
                                }
                                ids+=id;
                            }
                            message.setData(ids);
                        }
                    }

            }
            if(m.peer_id!=null){
                message.setToId(m.peer_id.user_id);
            }

            message.setTimeStamp(Date.from(Instant.ofEpochSecond(m.date)));
            //message.timeStamp=LocalDateTime.ofInstant(Instant.ofEpochSecond(), ZoneId.systemDefault())
            if(m.media!=null) {
                String msgDataAndSeparator = "";
                if (message.getData() != null && !message.getData().trim().isEmpty()) {
                    msgDataAndSeparator = message.getData().trim() + " | ";
                }
                if (m.media.extended_media != null) {
                    for (MessageExtendedMedia media : m.media.extended_media) {
                        if (media instanceof TLRPC.TL_messageExtendedMediaPreview) {
                            TLRPC.TL_messageExtendedMediaPreview preview = (TLRPC.TL_messageExtendedMediaPreview) media;
                            updateThumb(message, preview.thumb.bytes);

                        }
                    }
                    
                }
                if(m.media.document!=null) {
                    if(m.media.document instanceof TLRPC.TL_documentEmpty){
                        message.setData(msgDataAndSeparator + "Empty media");
                    }

                    if (m.media.document.thumbs != null && m.media.document.thumbs.size() > 0) {
                        for (TLRPC.PhotoSize thumb :m.media.document.thumbs) {
                            updateThumb(message, thumb.bytes);
                        }
                    }
                    message.setMediaMime(m.media.document.mime_type);
                }else
                if(m.media.photo!=null){
                    message.setMediaMime("image/jpeg");

                }else
                if(m.media.webpage!=null) {
                    message.setLink(true);
                    try {
                        for (TLRPC.Document doc : m.media.webpage.cached_page.documents) {
                            for (TLRPC.PhotoSize thumb : doc.thumbs) {
                                updateThumb(message, thumb.bytes);
                            }
                        }

                    } catch (Exception e) {
                        message.setThumb(null);
                    }
                    message.setMediaMime("link");

                } else if (m.media.description != null) {
                    message.setData(msgDataAndSeparator + "Desc: "+m.media.description);
                } else if (m.media.game != null) {
                    message.setData(msgDataAndSeparator + "Game: "+m.media.game.title);
                } else if (m.media.geo != null) {
                    message.setLatitude(m.media.geo.lat);
                    message.setLongitude(m.media.geo._long);
                    message.setMediaMime("geo");
                } else if (m.media.vcard != null) {
                    message.setData(msgDataAndSeparator + "Vcard: "+m.media.vcard);
                } else if (m.media.phone_number != null) {
                    message.setData(msgDataAndSeparator + "Phone: "+m.media.phone_number);
                } else if (m.media instanceof TLRPC.TL_messageMediaEmpty) {
                    //ignore see https://github.com/sepinf-inc/IPED/issues/1454
                    //message.setData(message.getData()+" Empty media");
                } else if (m.media instanceof TLRPC.TL_messageMediaPoll) {
                    TLRPC.TL_messageMediaPoll mpool=(TLRPC.TL_messageMediaPoll)m.media;
                    String text = "Pool: " + mpool.poll.question;
                    int i = 0;
                    for(TLRPC.PollAnswer a : mpool.poll.answers){
                       text += " | Answer " + (++i) + ": " + a.text;
                    }
                    text = msgDataAndSeparator + text;
                    message.setData(text);
                    
                }

            }
            
            if(m instanceof TLRPC.TL_messageEmpty){
                message.setData("Empty message");
            }
            

        }else{
            message.setData("unknow msg for decode");
        }
        if(message.getMediaMime()==null && message.getType()==null && (message.getData()==null || message.getData().isEmpty()) ){
            if(m.media!=null){
                //System.out.println(objToString(m.media));
            }else{
                //System.out.println(objToString(m));
            }
        }

    	                
    }


    @Override
    public void getChatData(ContactInterface chat) {
        if(chat!=null && c!=null){
            chat.setUsername(c.username);
            chat.setId(c.id);
            chat.setName(c.title);
            chat.setLastName(null);
            chat.setPhone(null);
        }
        
    }

    @Override
    public Map<String, Object> getAlltMetadata() {
        Map<String, Object> other = new TreeMap<>();

        Util.fieldsToMap(other, this.c);
        Util.fieldsToMap(other, cf);
        Util.fieldsToMap(other, this.u);
        Util.fieldsToMap(other, this.m);

        return other;
    }

    

    /** Flag "my" of messagePeerReaction, not read by the app sources. */
    private static final int PEER_REACTION_MY = 1 << 2;

    /** Peer as a dialog id: user id, or minus chat/channel id. 0 when absent. */
    private static long peerId(TLRPC.Peer peer) {
        if (peer == null) {
            return 0;
        }
        if (peer.user_id != 0) {
            return peer.user_id;
        }
        if (peer.chat_id != 0) {
            return -peer.chat_id;
        }
        return -peer.channel_id;
    }

    private static Date toDate(int seconds) {
        return seconds == 0 ? null : Date.from(Instant.ofEpochSecond(seconds));
    }

    private static Reaction newReaction(TLRPC.Reaction r, int count, long peerId, Date date, boolean fromMe) {
        if (r instanceof TLRPC.TL_reactionEmoji) {
            return new Reaction(((TLRPC.TL_reactionEmoji) r).emoticon, 0, false, count, peerId, date, fromMe);
        }
        if (r instanceof TLRPC.TL_reactionCustomEmoji) {
            return new Reaction(null, ((TLRPC.TL_reactionCustomEmoji) r).document_id, false, count, peerId, date, fromMe);
        }
        if (r instanceof TLRPC.TL_reactionPaid) {
            return new Reaction(null, 0, true, count, peerId, date, fromMe);
        }
        return null;
    }

    private static boolean sameReaction(ReactionData a, ReactionData b) {
        return a.isPaid() == b.isPaid() && a.getCustomEmojiId() == b.getCustomEmojiId()
                && (a.getEmoji() == null ? b.getEmoji() == null : a.getEmoji().equals(b.getEmoji()));
    }

    /**
     * Known reactors first (recent reactions and paid reaction senders), then, for each reaction, the count not
     * covered by them, as entries without a peer.
     */
    @Override
    public List<ReactionData> getReactions() {
        if (m == null || m.reactions == null) {
            return Collections.emptyList();
        }
        final List<ReactionData> list = new ArrayList<>();
        for (TLRPC.MessagePeerReaction pr : m.reactions.recent_reactions) {
            final Reaction r = newReaction(pr.reaction, 1, peerId(pr.peer_id), toDate(pr.date), (pr.flags & PEER_REACTION_MY) != 0);
            if (r != null) {
                list.add(r);
            }
        }
        for (TLRPC.MessageReactor mr : m.reactions.top_reactors) {
            if (mr.count > 0) {
                list.add(new Reaction(null, 0, true, mr.count, mr.anonymous ? 0 : peerId(mr.peer_id), null, mr.my));
            }
        }
        final int known = list.size();
        for (TLRPC.ReactionCount rc : m.reactions.results) {
            final Reaction total = newReaction(rc.reaction, rc.count, 0, null, false);
            if (total == null) {
                continue;
            }
            int remaining = rc.count;
            boolean mine = false;
            for (int i = 0; i < known; i++) {
                final ReactionData r = list.get(i);
                if (sameReaction(r, total)) {
                    remaining -= r.getCount();
                    mine |= r.isFromMe();
                }
            }
            if ((rc.chosen || (rc.flags & 1) != 0) && !mine && remaining > 0) {
                list.add(newReaction(rc.reaction, 1, 0, null, true));
                remaining--;
            }
            if (remaining > 0) {
                list.add(newReaction(rc.reaction, remaining, 0, null, false));
            }
        }
        return list;
    }

    @Override
    public ForwardData getForward() {
        if (m == null || m.fwd_from == null) {
            return null;
        }
        final TLRPC.MessageFwdHeader f = m.fwd_from;
        return new Forward(peerId(f.from_id), emptyToNull(f.from_name), emptyToNull(f.post_author), toDate(f.date));
    }

    @Override
    public ReplyData getReply() {
        if (m == null || m.reply_to == null) {
            return null;
        }
        final TLRPC.MessageReplyHeader r = m.reply_to;
        final long peer = peerId(r.reply_to_peer_id != null ? r.reply_to_peer_id : r.peer);
        final String quote = emptyToNull(r.quote_text);
        if (r.reply_to_msg_id == 0 && r.story_id == 0 && quote == null) {
            return null;
        }
        return new Reply(r.reply_to_msg_id, peer, quote, r.story_id);
    }

    private static String emptyToNull(String s) {
        return s == null || s.isEmpty() ? null : s;
    }

    @Override
    public List<String> getDocumentNames() {
        ArrayList<String> list=new ArrayList<>();
        if(m!=null && m.media!=null && m.media.document!=null){
             list.add(m.media.document.id+"");
             for( DocumentAttribute at :m.media.document.attributes){
                //tentar achar pelo nome do arquivo original
                if(at.file_name!=null){
                	list.add(at.file_name);
                }
            }
         }
        return list;
    }

    @Override
    public List<PhotoData> getPhotoData() {
        ArrayList<PhotoData> list=new ArrayList<>();
        if(u!=null && u.photo!=null){
            if(u.photo.photo_big!=null){
                Photo p=new Photo();
                p.setName(""+ u.photo.photo_big.volume_id + "_" + u.photo.photo_big.local_id);
                list.add(p);
            }
            if(u.photo.photo_small!=null){
                Photo p=new Photo();
                p.setName(""+ u.photo.photo_small.volume_id + "_" + u.photo.photo_small.local_id);
                list.add(p);
            }
            
        }
        if(m!=null && m.media!=null){
            if(m.media.photo!=null){
                if(m.media.photo.sizes!=null &&m.media.photo.sizes.size()>0){
                    list.addAll(getPhotosFromSize(m.media.photo.sizes));
                }
            }
            if(m.media.webpage!=null){
                if(m.media.webpage.photo!=null && m.media.webpage.photo.sizes!=null){
                    list.addAll(getPhotosFromSize(m.media.webpage.photo.sizes));
                }
            }
            if(m.media.document!=null){
                if(m.media.document.thumbs!=null){
                    list.addAll(getPhotosFromSize(m.media.document.thumbs));
                }
            }
        }
        if(c!=null && c.photo!=null){
            if(c.photo.photo_big!=null){
                Photo p=new Photo();
                p.setName(""+ c.photo.photo_big.volume_id + "_" + c.photo.photo_big.local_id);
                list.add(p);
            }
            if(c.photo.photo_small!=null){
                Photo p=new Photo();
                p.setName(""+ c.photo.photo_small.volume_id + "_" + c.photo.photo_small.local_id);
                list.add(p);
            }
        }
        return list;
    }
    
    private List<PhotoData> getPhotosFromSize(ArrayList<TLRPC.PhotoSize> photos){
        ArrayList<PhotoData> l=new ArrayList<PhotoData>();
        if(photos==null){
            return l;
        }
        for(TLRPC.PhotoSize photo:photos){
            if(photo.location!=null){
                Photo p=new Photo();

                p.setName(photo.location.volume_id+"_"+photo.location.local_id);
                p.setSize(photo.size);
                l.add(p);
            }
        }
        return l;
    }

    @Override
    public long getDocumentSize() {
        if(m!=null && m.media!=null && m.media.document!=null){
            return m.media.document.size;
        }
        return -1;
    }
    public static Connection createConnection(String database){
         try {
                Class.forName("org.sqlite.JDBC");
                return DriverManager.getConnection("jdbc:sqlite:"+database);
            } catch (Exception ex ) {
                System.err.println(ex.toString());
            }

        return null;
    }
    public static Object load(byte[] data){
        return decode(data, TLRPC.User::TLdeserialize);
    }

    
    
    
    
    
    
}
