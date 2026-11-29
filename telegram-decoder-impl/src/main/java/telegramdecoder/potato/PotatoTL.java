package telegramdecoder.potato;

import java.util.ArrayList;
import java.util.HashMap;

import org.telegram.tgnet.InputSerializedData;
import org.telegram.tgnet.OutputSerializedData;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.Vector;
import org.telegram.tgnet.tl.TL_keyboard;

import android.text.TextUtils;

/**
 * TL objects of Potato Chat (Java package {@code org.tato}), a fork of Telegram for Android that keeps 32 bit
 * ids and has its own constructors for messages, users and several nested objects.
 *
 * {@link #create} is called by {@code TLObject.TLdeserialize} for the constructors unknown to the upstream code,
 * so these objects are found at any nesting level without changing the upstream dispatchers.
 *
 * The layouts were copied from the {@code readParams} methods of the decompiled app (TatoTalk 26112010, classes
 * {@code org.tato.tgnet.d0} and {@code org.tato.tgnet.u}, named in the comments below since the app is
 * obfuscated). Classes named after their constructor have no known name.
 *
 * Not supported: media {@code 0xeb8623b0} (rich url), {@code 0x2f03b0ea} (game share) and {@code 0x42439227}
 * (payment), which depend on further Potato object trees.
 */
public final class PotatoTL {

    private PotatoTL() {
    }

    /** Returns a new, unread object for a Potato constructor of the given abstract type, or null. */
    @SuppressWarnings("unchecked")
    public static <T extends TLObject> T create(Class<T> type, int constructor) {
        TLObject result = null;
        if (type == TLRPC.Message.class) {
            result = createMessage(constructor);
        } else if (type == TLRPC.MessageMedia.class) {
            result = createMedia(constructor);
        } else if (type == TLRPC.MessageAction.class) {
            result = createAction(constructor);
        } else if (type == TLRPC.User.class) {
            switch (constructor) {
                case TL_user_potato.constructor:
                    result = new TL_user_potato();
                    break;
                case TL_user_potato_layer2.constructor:
                    result = new TL_user_potato_layer2();
                    break;
            }
        } else if (type == TLRPC.Chat.class) {
            switch (constructor) {
                case TL_chat_potato.constructor:
                    result = new TL_chat_potato();
                    break;
                case TL_geoChat.constructor:
                    result = new TL_geoChat();
                    break;
            }
        } else if (type == TLRPC.FileLocation.class) {
            if (constructor == TL_fileLocation_potato.constructor) {
                result = new TL_fileLocation_potato();
            }
        } else if (type == TLRPC.DocumentAttribute.class) {
            if (constructor == TL_documentAttribute_c25cc83d.constructor) {
                result = new TL_documentAttribute_c25cc83d();
            }
        } else if (type == TLRPC.InputStickerSet.class) {
            if (constructor == TL_inputStickerSet_689bcdc1.constructor) {
                result = new TL_inputStickerSet_689bcdc1();
            }
        } else if (type == TLRPC.ReplyMarkup.class) {
            if (constructor == TL_replyKeyboardMarkup_potato.constructor) {
                result = new TL_replyKeyboardMarkup_potato();
            }
        } else if (type == TL_keyboard.KeyboardButton.class) {
            if (constructor == TL_keyboardButton_potato.constructor) {
                result = new TL_keyboardButton_potato();
            }
        }
        return (T) result;
    }

    private static TLRPC.Message createMessage(int constructor) {
        switch (constructor) {
            case TL_message_potato.constructor:
                return new TL_message_potato();
            case TL_message_potato_layer2.constructor:
                return new TL_message_potato_layer2();
            case TL_message_potato_layer1.constructor:
                return new TL_message_potato_layer1();
            case TL_messageService_potato.constructor:
                return new TL_messageService_potato();
            case TL_messageTip.constructor:
                return new TL_messageTip();
            default:
                return null;
        }
    }

    private static TLRPC.MessageMedia createMedia(int constructor) {
        switch (constructor) {
            case TL_messageMediaContact_potato.constructor:
                return new TL_messageMediaContact_potato();
            case TL_messageMedia_d0d457d5.constructor:
                return new TL_messageMedia_d0d457d5();
            case TL_messageMedia_eb442d20.constructor:
                return new TL_messageMedia_eb442d20();
            case TL_messageMedia_3cbdb1c6.constructor:
                return new TL_messageMedia_3cbdb1c6();
            case TL_messageMediaUrlPhoto.constructor:
                return new TL_messageMediaUrlPhoto();
            case TL_messageMediaFans.constructor:
                return new TL_messageMediaFans();
            case TL_messageMediaFansPost.constructor:
                return new TL_messageMediaFansPost();
            case TL_messageMediaRedPacket.constructor:
                return new TL_messageMediaRedPacket();
            case TL_messageMediaRedPacket_v2.constructor:
                return new TL_messageMediaRedPacket_v2();
            case TL_messageMediaMoment.constructor:
                return new TL_messageMediaMoment();
            case TL_messageMediaSvg.constructor:
                return new TL_messageMediaSvg();
            default:
                return null;
        }
    }

    private static TLRPC.MessageAction createAction(int constructor) {
        switch (constructor) {
            case TL_messageActionGeoChatCreate.constructor:
                return new TL_messageActionGeoChatCreate();
            case TL_messageActionGeoChatCheckin.constructor:
                return new TL_messageActionGeoChatCheckin();
            case TL_messageAction_20b8d9b3.constructor:
                return new TL_messageAction_20b8d9b3();
            case TL_messageAction_c559c2b8.constructor:
                return new TL_messageAction_c559c2b8();
            case TL_messageAction_d1edec91.constructor:
                return new TL_messageAction_d1edec91();
            case TL_messageActionRedPacketReceived.constructor:
                return new TL_messageActionRedPacketReceived();
            case TL_messageActionRedPacketReceived_v2.constructor:
                return new TL_messageActionRedPacketReceived_v2();
            default:
                return null;
        }
    }

    private static TLRPC.Peer userPeer(int userId) {
        TLRPC.Peer peer = new TLRPC.TL_peerUser();
        peer.user_id = userId;
        return peer;
    }

    private static TLRPC.TL_messageReplyHeader replyHeader(int msgId) {
        TLRPC.TL_messageReplyHeader reply = new TLRPC.TL_messageReplyHeader();
        reply.flags |= 16;
        reply.reply_to_msg_id = msgId;
        return reply;
    }

    private static TLRPC.TL_dataJSON readDataJSON(InputSerializedData stream, boolean exception) {
        return TLRPC.TL_dataJSON.TLdeserialize(stream, stream.readInt32(exception), exception);
    }

    private static TLRPC.Peer readPeer(InputSerializedData stream, boolean exception) {
        return TLRPC.Peer.TLdeserialize(stream, stream.readInt32(exception), exception);
    }

    private static <T> T unknown(String type, int constructor, boolean exception) {
        if (exception) {
            throw new RuntimeException(String.format("can't parse magic %x in %s", constructor, type));
        }
        return null;
    }

    private static void unsupportedWrite() {
        throw new UnsupportedOperationException("Potato Chat objects are read only");
    }

    // ---------------------------------------------------------------- messages

    /** Common layout of the Potato messages; the versions differ in the optional parts. App class d0.pn. */
    private static abstract class PotatoMessage extends TLRPC.TL_message {
        public int flags2;
        public boolean deleted;
        public boolean mediaExpired;
        public boolean award_enabled;
        public boolean rewardEnable;

        abstract boolean hasFlags2();

        abstract boolean hasThreadInfo();

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            out = hasFlag(flags, FLAG_1);
            mentioned = hasFlag(flags, FLAG_4);
            media_unread = hasFlag(flags, FLAG_5);
            silent = hasFlag(flags, FLAG_13);
            post = hasFlag(flags, FLAG_14);
            deleted = hasFlag(flags, FLAG_30);
            mediaExpired = hasFlag(flags, FLAG_31);
            award_enabled = hasFlag(flags, FLAG_18);
            rewardEnable = hasFlag(flags, FLAG_12);
            if (hasFlags2()) {
                flags2 = stream.readInt32(exception);
            }
            id = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_8)) {
                from_id = userPeer(stream.readInt32(exception));
            }
            peer_id = readPeer(stream, exception);
            if (hasFlag(flags, FLAG_2)) {
                fwd_from = TLRPC.MessageFwdHeader.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags, FLAG_11)) {
                via_bot_id = stream.readInt32(exception);
            }
            if (hasFlag(flags, FLAG_3)) {
                reply_to = replyHeader(stream.readInt32(exception));
            }
            date = stream.readInt32(exception);
            message = stream.readString(exception);
            if (hasFlag(flags, FLAG_9)) {
                media = TLRPC.MessageMedia.TLdeserialize(stream, stream.readInt32(exception), exception);
                if (media != null) {
                    ttl = media.ttl_seconds;
                }
                // Potato keeps the caption of photos and documents in the media, with an empty message
                if (media != null && !TextUtils.isEmpty(media.captionLegacy) && TextUtils.isEmpty(message)) {
                    message = media.captionLegacy;
                }
            }
            if (hasFlag(flags, FLAG_6)) {
                reply_markup = TLRPC.ReplyMarkup.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags, FLAG_7)) {
                entities = Vector.deserialize(stream, TLRPC.MessageEntity::TLdeserialize, exception);
            }
            if (hasFlag(flags, FLAG_10)) {
                views = stream.readInt32(exception);
            }
            if (hasFlag(flags, FLAG_15)) {
                edit_date = stream.readInt32(exception);
            }
            if (hasFlag(flags, FLAG_16)) {
                post_author = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_17)) {
                grouped_id = stream.readInt64(exception);
            }
            if (hasFlag(flags, FLAG_29)) {
                readAttachPath(stream.readString(exception));
            }
            if (hasFlag(flags, FLAG_2) && id < 0) {
                fwd_msg_id = stream.readInt32(exception);
            }
            if (hasFlag(flags, FLAG_19)) {
                reply_to = TLRPC.MessageReplyHeader.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (!hasFlags2()) {
                return;
            }
            if (hasFlag(flags2, FLAG_1)) {
                ttl_period = stream.readInt32(exception);
            }
            if (!hasThreadInfo()) {
                return;
            }
            if (hasFlag(flags2, FLAG_2)) {
                replies = TLRPC.MessageReplies.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            edit_hide = hasFlag(flags2, FLAG_3);
            if (hasFlag(flags2, FLAG_4)) {
                reactions = TLRPC.MessageReactions.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags2, FLAG_5)) {
                TLRPC.Peer fromPeer = readPeer(stream, exception);
                if (fromPeer != null) {
                    from_id = fromPeer;
                    if (fromPeer.channel_id != 0) {
                        out = false;
                    }
                }
            }
        }

        private void readAttachPath(String value) {
            attachPath = value;
            if (id < 0 && value != null && value.startsWith("||")) {
                String[] args = value.split("\\|\\|");
                if (args.length > 0) {
                    params = new HashMap<>();
                    for (int a = 1; a < args.length - 1; a++) {
                        String[] pair = args[a].split("\\|=\\|");
                        if (pair.length == 2) {
                            params.put(pair[0], pair[1]);
                        }
                    }
                    attachPath = args[args.length - 1];
                }
            }
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** Newest message: replies, reactions and sender peer. App class d0.pn. */
    public static class TL_message_potato extends PotatoMessage {
        public static final int constructor = 0x81ff9c4a;

        @Override
        boolean hasFlags2() {
            return true;
        }

        @Override
        boolean hasThreadInfo() {
            return true;
        }
    }

    /** App class d0.zq. */
    public static class TL_message_potato_layer2 extends PotatoMessage {
        public static final int constructor = 0x41df7460;

        @Override
        boolean hasFlags2() {
            return true;
        }

        @Override
        boolean hasThreadInfo() {
            return false;
        }
    }

    /** Message without {@code flags2}. App class d0.yq. */
    public static class TL_message_potato_layer1 extends PotatoMessage {
        public static final int constructor = 0x71c99000;

        @Override
        boolean hasFlags2() {
            return false;
        }

        @Override
        boolean hasThreadInfo() {
            return false;
        }
    }

    /** App class d0.qp (dispatched as 0x8c75c832). */
    public static class TL_messageService_potato extends TLRPC.TL_messageService {
        public static final int constructor = 0x8c75c832;

        public int flags2;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            unread = hasFlag(flags, FLAG_0);
            out = hasFlag(flags, FLAG_1);
            mentioned = hasFlag(flags, FLAG_4);
            media_unread = hasFlag(flags, FLAG_5);
            silent = hasFlag(flags, FLAG_13);
            post = hasFlag(flags, FLAG_14);
            flags2 = stream.readInt32(exception);
            id = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_8)) {
                from_id = userPeer(stream.readInt32(exception));
            }
            peer_id = readPeer(stream, exception);
            if (hasFlag(flags, FLAG_3)) {
                reply_to = replyHeader(stream.readInt32(exception));
            }
            date = stream.readInt32(exception);
            action = TLRPC.MessageAction.TLdeserialize(stream, stream.readInt32(exception), exception);
            if (hasFlag(flags2, FLAG_1)) {
                ttl_period = stream.readInt32(exception);
            }
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** Service message of a tip. App class u.f9. */
    public static class TL_messageTip extends TLRPC.TL_messageService {
        public static final int constructor = 0x1bf84d13;

        public TipAction tipAction;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            out = hasFlag(flags, FLAG_1);
            mentioned = hasFlag(flags, FLAG_4);
            media_unread = hasFlag(flags, FLAG_5);
            silent = hasFlag(flags, FLAG_13);
            post = hasFlag(flags, FLAG_14);
            id = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_8)) {
                from_id = userPeer(stream.readInt32(exception));
            }
            peer_id = readPeer(stream, exception);
            if (hasFlag(flags, FLAG_3)) {
                reply_to = replyHeader(stream.readInt32(exception));
            }
            date = stream.readInt32(exception);
            tipAction = TipAction.read(stream, exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** App class u.a1 (MessageTipAction) and its four constructors. */
    public static class TipAction {
        public int constructor;
        public int flags;
        public String copywriting;
        public long end_date;
        public TLRPC.TL_dataJSON meta;
        public ArrayList<Svg> svgs = new ArrayList<>();

        static TipAction read(InputSerializedData stream, boolean exception) {
            TipAction result = new TipAction();
            result.constructor = stream.readInt32(exception);
            switch (result.constructor) {
                case 0x813bf97a:
                    break;
                case 0xb98f54d0:
                    result.flags = stream.readInt32(exception);
                    result.svgs.add(Svg.read(stream, exception));
                    if (hasFlag(result.flags, TLObject.FLAG_0)) {
                        result.end_date = stream.readInt64(exception);
                    }
                    break;
                case 0x65300880:
                    result.flags = stream.readInt32(exception);
                    if (hasFlag(result.flags, TLObject.FLAG_0)) {
                        result.meta = readDataJSON(stream, exception);
                    }
                    int magic = stream.readInt32(exception);
                    if (magic != Vector.constructor) {
                        return unknown("Vector", magic, exception);
                    }
                    int count = stream.readInt32(exception);
                    for (int a = 0; a < count; a++) {
                        Svg svg = Svg.read(stream, exception);
                        if (svg == null) {
                            return result;
                        }
                        result.svgs.add(svg);
                    }
                    if (hasFlag(result.flags, TLObject.FLAG_1)) {
                        result.end_date = stream.readInt64(exception);
                    }
                    break;
                case 0x7806aa4d:
                    result.copywriting = stream.readString(exception);
                    result.end_date = stream.readInt64(exception);
                    break;
                default:
                    return unknown("MessageTipAction", result.constructor, exception);
            }
            return result;
        }
    }

    /** App class u.n1 (PT_MediaSvg): u.ya has the fields, u.za is empty. */
    public static class Svg {
        public int flag;
        public int date;
        public String mime_type;
        public int size;
        public int width;
        public int height;
        public byte[] bytes;

        static Svg read(InputSerializedData stream, boolean exception) {
            int constructor = stream.readInt32(exception);
            Svg result = new Svg();
            switch (constructor) {
                case 0x0d8e3c0b:
                    result.flag = stream.readInt32(exception);
                    result.date = stream.readInt32(exception);
                    result.mime_type = stream.readString(exception);
                    result.size = stream.readInt32(exception);
                    result.width = stream.readInt32(exception);
                    result.height = stream.readInt32(exception);
                    result.bytes = stream.readByteArray(exception);
                    break;
                case 0x194759b0:
                    break;
                default:
                    return unknown("PT_MediaSvg", constructor, exception);
            }
            return result;
        }
    }

    private static boolean hasFlag(int flags, int flag) {
        return (flags & flag) != 0;
    }

    // ---------------------------------------------------------------- users and chats

    /** Newest user: has the email. App class d0.j90. */
    public static class TL_user_potato extends TLRPC.TL_user {
        public static final int constructor = 0x4e528244;

        public boolean star;
        public boolean hasAlias;
        public boolean showPhoto;
        public boolean groupShowPhoto;
        public String restriction_reason_text;
        public int stories_max_id_potato;
        public int color_id;
        public long background_emoji_id;
        public String email;

        boolean hasEmail() {
            return true;
        }

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            self = hasFlag(flags, FLAG_10);
            contact = hasFlag(flags, FLAG_11);
            mutual_contact = hasFlag(flags, FLAG_12);
            deleted = hasFlag(flags, FLAG_13);
            bot = hasFlag(flags, FLAG_14);
            bot_chat_history = hasFlag(flags, FLAG_15);
            bot_nochats = hasFlag(flags, FLAG_16);
            verified = hasFlag(flags, FLAG_17);
            restricted = hasFlag(flags, FLAG_18);
            min = hasFlag(flags, FLAG_20);
            bot_inline_geo = hasFlag(flags, FLAG_21);
            support = hasFlag(flags, FLAG_23);
            scam = hasFlag(flags, FLAG_24);
            apply_min_photo = hasFlag(flags, FLAG_25);
            fake = hasFlag(flags, FLAG_26);
            bot_attach_menu = hasFlag(flags, FLAG_27);
            premium = hasFlag(flags, FLAG_28);
            attach_menu_enabled = hasFlag(flags, FLAG_29);
            flags2 = stream.readInt32(exception);
            bot_can_edit = hasFlag(flags2, FLAG_1);
            close_friend = hasFlag(flags2, FLAG_2);
            stories_hidden = hasFlag(flags2, FLAG_3);
            stories_unavailable = hasFlag(flags2, FLAG_4);
            star = hasFlag(flags2, FLAG_8);
            hasAlias = hasFlag(flags2, FLAG_11);
            showPhoto = hasFlag(flags2, FLAG_12);
            groupShowPhoto = hasFlag(flags2, FLAG_13);
            id = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                access_hash = stream.readInt64(exception);
            }
            if (hasFlag(flags, FLAG_1)) {
                first_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_2)) {
                last_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_3)) {
                username = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_4)) {
                phone = stream.readString(exception);
                // Potato stores the phone masked with zeros ("000000000000"): there is no number
                if (phone != null && phone.matches("0+")) {
                    phone = null;
                }
            }
            if (hasFlag(flags, FLAG_5)) {
                photo = TLRPC.UserProfilePhoto.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags, FLAG_6)) {
                status = TLRPC.UserStatus.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags, FLAG_14)) {
                bot_info_version = stream.readInt32(exception);
            }
            if (hasFlag(flags, FLAG_18)) {
                restriction_reason_text = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_19)) {
                bot_inline_placeholder = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_22)) {
                lang_code = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_30)) {
                emoji_status = TLRPC.EmojiStatus.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags2, FLAG_0)) {
                usernames = Vector.deserialize(stream, TLRPC.TL_username::TLdeserialize, exception);
            }
            if (hasFlag(flags2, FLAG_5)) {
                stories_max_id_potato = stream.readInt32(exception);
            }
            if (hasFlag(flags2, FLAG_7)) {
                color_id = stream.readInt32(exception);
            }
            if (hasFlag(flags2, FLAG_6)) {
                background_emoji_id = stream.readInt64(exception);
            }
            if (hasEmail() && hasFlag(flags2, FLAG_16)) {
                email = stream.readString(exception);
            }
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** User without the email. App class d0.ia0. */
    public static class TL_user_potato_layer2 extends TL_user_potato {
        public static final int constructor = 0xbcb626c1;

        @Override
        boolean hasEmail() {
            return false;
        }
    }

    /** Basic group. App class d0.ba. */
    public static class TL_chat_potato extends TLRPC.TL_chat {
        public static final int constructor = 0xb7e37196;

        public boolean admins_enabled;
        public boolean admin;
        public String restriction_reason_text;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            creator = hasFlag(flags, FLAG_0);
            kicked = hasFlag(flags, FLAG_1);
            left = hasFlag(flags, FLAG_2);
            admins_enabled = hasFlag(flags, FLAG_3);
            admin = hasFlag(flags, FLAG_4);
            deactivated = hasFlag(flags, FLAG_5);
            id = stream.readInt32(exception);
            title = stream.readString(exception);
            photo = TLRPC.ChatPhoto.TLdeserialize(stream, stream.readInt32(exception), exception);
            participants_count = stream.readInt32(exception);
            date = stream.readInt32(exception);
            version = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_6)) {
                migrated_to = TLRPC.InputChannel.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
            if (hasFlag(flags, FLAG_9)) {
                restricted = true;
                restriction_reason_text = stream.readString(exception);
            }
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** Geo chat of old Telegram layers, kept by Potato. App class d0.cg. */
    public static class TL_geoChat extends TLRPC.TL_chat {
        public static final int constructor = 0x75eaea5a;

        public String address;
        public String venue;
        public TLRPC.GeoPoint geo;
        public boolean checked_in;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            id = stream.readInt32(exception);
            access_hash = stream.readInt64(exception);
            title = stream.readString(exception);
            address = stream.readString(exception);
            venue = stream.readString(exception);
            geo = TLRPC.GeoPoint.TLdeserialize(stream, stream.readInt32(exception), exception);
            photo = TLRPC.ChatPhoto.TLdeserialize(stream, stream.readInt32(exception), exception);
            participants_count = stream.readInt32(exception);
            date = stream.readInt32(exception);
            checked_in = stream.readBool(exception);
            version = stream.readInt32(exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /**
     * Unlike Telegram, the sizes of the same photo differ in {@code volume_id} and share {@code local_id}.
     * App class d0.uf.
     */
    public static class TL_fileLocation_potato extends TLRPC.FileLocation {
        public static final int constructor = 0x44071204;

        public int flags;
        public boolean canCdn;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            canCdn = hasFlag(flags, FLAG_0);
            dc_id = stream.readInt32(exception);
            volume_id = stream.readInt64(exception);
            local_id = stream.readInt32(exception);
            secret = stream.readInt64(exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    // ---------------------------------------------------------------- service actions

    private static abstract class PotatoAction extends TLRPC.MessageAction {
        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** App class d0.ho. */
    public static class TL_messageActionGeoChatCreate extends PotatoAction {
        public static final int constructor = 0x6f038ebc;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            title = stream.readString(exception);
            address = stream.readString(exception);
        }
    }

    /** App class d0.go. */
    public static class TL_messageActionGeoChatCheckin extends PotatoAction {
        public static final int constructor = 0x0c7d53de;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
        }
    }

    /** App class d0.ao. */
    public static class TL_messageAction_20b8d9b3 extends PotatoAction {
        public static final int constructor = 0x20b8d9b3;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            inviter_id = stream.readInt32(exception);
        }
    }

    /** App class u.q8. */
    public static class TL_messageAction_c559c2b8 extends PotatoAction {
        public static final int constructor = 0xc559c2b8;

        public int contact_id;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            contact_id = stream.readInt32(exception);
        }
    }

    /** App class u.t8. */
    public static class TL_messageAction_d1edec91 extends PotatoAction {
        public static final int constructor = 0xd1edec91;

        public int owner;
        public int to_user;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            owner = stream.readInt32(exception);
            to_user = stream.readInt32(exception);
        }
    }

    /** App class u.r8. */
    public static class TL_messageActionRedPacketReceived extends PotatoAction {
        public static final int constructor = 0x90356d2e;

        public TLRPC.Peer receiver;
        public TLRPC.Peer sender;
        public TLRPC.TL_dataJSON data;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            receiver = readPeer(stream, exception);
            sender = readPeer(stream, exception);
            data = readDataJSON(stream, exception);
        }
    }

    /** App class u.s8. */
    public static class TL_messageActionRedPacketReceived_v2 extends PotatoAction {
        public static final int constructor = 0x0d15eaeb;

        public int type;
        public TLRPC.Peer receiver;
        public TLRPC.Peer sender;
        public TLRPC.TL_dataJSON data;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                type = stream.readInt32(exception);
            }
            receiver = readPeer(stream, exception);
            sender = readPeer(stream, exception);
            data = readDataJSON(stream, exception);
        }
    }

    // ---------------------------------------------------------------- media

    private static abstract class PotatoMedia extends TLRPC.MessageMedia {
        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** Media that is only a JSON document. */
    private static abstract class PotatoJsonMedia extends PotatoMedia {
        public TLRPC.TL_dataJSON data;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            data = readDataJSON(stream, exception);
        }
    }

    /** App class d0.pp. */
    public static class TL_messageMediaContact_potato extends PotatoMedia {
        public static final int constructor = 0xe70075c7;

        public String source;
        public long expire_time;
        public String from_source;
        public int chat_type;
        public int chat_id;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            phone_number = stream.readString(exception);
            first_name = stream.readString(exception);
            last_name = stream.readString(exception);
            user_id = stream.readInt32(exception);
            source = stream.readString(exception);
            expire_time = stream.readInt64(exception);
            if (hasFlag(flags, FLAG_0)) {
                from_source = stream.readString(exception);
            }
            chat_type = stream.readInt32(exception);
            chat_id = stream.readInt32(exception);
        }
    }

    /** App class u.c9. */
    public static class TL_messageMedia_d0d457d5 extends PotatoJsonMedia {
        public static final int constructor = 0xd0d457d5;
    }

    /** App class u.e9. */
    public static class TL_messageMedia_eb442d20 extends PotatoJsonMedia {
        public static final int constructor = 0xeb442d20;
    }

    /** App class u.z8. */
    public static class TL_messageMedia_3cbdb1c6 extends PotatoMedia {
        public static final int constructor = 0x3cbdb1c6;

        public int type;
        public TLRPC.TL_dataJSON data;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                type = stream.readInt32(exception);
            }
            data = readDataJSON(stream, exception);
        }
    }

    /** App class u.y0. */
    public static class TL_messageMediaUrlPhoto extends PotatoMedia {
        public static final int constructor = 0xe8086e35;

        public String url;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                url = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_1)) {
                photo = TLRPC.Photo.TLdeserialize(stream, stream.readInt32(exception), exception);
            }
        }
    }

    /** App class u.w8. */
    public static class TL_messageMediaFans extends PotatoMedia {
        public static final int constructor = 0xf5860067;

        public String username;
        public long fans_id;
        public String file_id;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_1)) {
                first_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_2)) {
                last_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_3)) {
                username = stream.readString(exception);
            }
            fans_id = stream.readInt64(exception);
            file_id = stream.readString(exception);
        }
    }

    /** App class u.v8. */
    public static class TL_messageMediaFansPost extends PotatoMedia {
        public static final int constructor = 0x15bd6e0e;

        public boolean is_video;
        public boolean is_paid;
        public long post_id;
        public String username;
        public long fans_id;
        public String file_id;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            is_video = hasFlag(flags, FLAG_0);
            is_paid = hasFlag(flags, FLAG_5);
            post_id = stream.readInt64(exception);
            if (hasFlag(flags, FLAG_1)) {
                title = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_2)) {
                first_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_3)) {
                last_name = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_4)) {
                username = stream.readString(exception);
            }
            fans_id = stream.readInt64(exception);
            file_id = stream.readString(exception);
        }
    }

    /** App class u.z0. */
    public static class TL_messageMediaRedPacket extends PotatoMedia {
        public static final int constructor = 0x0aa85a80;

        public int code;
        public boolean received;
        public boolean been_received;
        public boolean all_received;
        public boolean expired;
        public TLRPC.TL_dataJSON data;
        public String caption;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                code = stream.readInt32(exception);
            }
            received = hasFlag(flags, FLAG_1);
            been_received = hasFlag(flags, FLAG_2);
            all_received = hasFlag(flags, FLAG_3);
            data = readDataJSON(stream, exception);
            if (hasFlag(flags, FLAG_4)) {
                caption = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_5)) {
                ttl_seconds = stream.readInt32(exception);
            }
            expired = hasFlag(flags, FLAG_6);
        }
    }

    /** App class u.x0. */
    public static class TL_messageMediaRedPacket_v2 extends PotatoMedia {
        public static final int constructor = 0x4d68efa6;

        public boolean received;
        public boolean been_received;
        public boolean all_received;
        public boolean expired;
        public TLRPC.TL_dataJSON data;
        public String caption;
        public int type;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            received = hasFlag(flags, FLAG_1);
            been_received = hasFlag(flags, FLAG_2);
            all_received = hasFlag(flags, FLAG_3);
            data = readDataJSON(stream, exception);
            if (hasFlag(flags, FLAG_4)) {
                caption = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_5)) {
                ttl_seconds = stream.readInt32(exception);
            }
            expired = hasFlag(flags, FLAG_6);
            if (hasFlag(flags, FLAG_7)) {
                type = stream.readInt32(exception);
            }
        }
    }

    /** Shared post of the "moments" timeline. App class u.y8. */
    public static class TL_messageMediaMoment extends PotatoMedia {
        public static final int constructor = 0x13078420;

        public String text;
        public ArrayList<TLRPC.Photo> photos = new ArrayList<>();
        public int from_id;
        public int date;
        public TLRPC.TL_dataJSON data;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            text = stream.readString(exception);
            if (hasFlag(flags, FLAG_0)) {
                photos = Vector.deserialize(stream, TLRPC.Photo::TLdeserialize, exception);
            }
            from_id = stream.readInt32(exception);
            date = stream.readInt32(exception);
            data = readDataJSON(stream, exception);
        }
    }

    /** App class u.d9. */
    public static class TL_messageMediaSvg extends PotatoMedia {
        public static final int constructor = 0xb24511f4;

        public Svg svg;
        public String caption;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            if (hasFlag(flags, FLAG_0)) {
                svg = Svg.read(stream, exception);
            }
            if (hasFlag(flags, FLAG_1)) {
                caption = stream.readString(exception);
            }
            if (hasFlag(flags, FLAG_2)) {
                ttl_seconds = stream.readInt32(exception);
            }
        }
    }

    // ---------------------------------------------------------------- other nested objects

    /** Attribute without fields. App class d0.qe. */
    public static class TL_documentAttribute_c25cc83d extends TLRPC.DocumentAttribute {
        public static final int constructor = 0xc25cc83d;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** App class d0.em. */
    public static class TL_inputStickerSet_689bcdc1 extends TLRPC.InputStickerSet {
        public static final int constructor = 0x689bcdc1;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            short_name = stream.readString(exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** App class u.oa. */
    public static class TL_replyKeyboardMarkup_potato extends TLRPC.TL_replyKeyboardMarkup {
        public static final int constructor = 0x3d7b320b;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            flags = stream.readInt32(exception);
            resize = hasFlag(flags, FLAG_0);
            single_use = hasFlag(flags, FLAG_1);
            selective = hasFlag(flags, FLAG_2);
            rows = Vector.deserialize(stream, TL_keyboard.KeyboardButtonRow::TLdeserialize, exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }

    /** App class d0.vl. */
    public static class TL_keyboardButton_potato extends TL_keyboard.TL_keyboardButton {
        public static final int constructor = 0xe1746d0a;

        @Override
        public void readParams(InputSerializedData stream, boolean exception) {
            text = stream.readString(exception);
        }

        @Override
        public void serializeToStream(OutputSerializedData stream) {
            unsupportedWrite();
        }
    }
}
