package cn.oyzh.fx.xserver.extension;

import static cn.oyzh.fx.xserver.util.X11Arrays.*;

import com.github.moaxcp.x11.protocol.XProtocolPlugin;
import com.github.moaxcp.x11.protocol.XRequest;
import com.github.moaxcp.x11.protocol.xc_misc.GetVersion;
import com.github.moaxcp.x11.protocol.xc_misc.GetVersionReply;
import com.github.moaxcp.x11.protocol.xc_misc.GetXIDList;
import com.github.moaxcp.x11.protocol.xc_misc.GetXIDListReply;
import com.github.moaxcp.x11.protocol.xc_misc.GetXIDRange;
import com.github.moaxcp.x11.protocol.xc_misc.GetXIDRangeReply;
import com.github.moaxcp.x11.protocol.xc_misc.XcMiscplugin;
import cn.oyzh.fx.xserver.XServer;
import cn.oyzh.fx.xserver.client.ClientConnection;
import cn.oyzh.fx.xserver.resource.ResourceTable;
import java.util.ArrayList;
import java.util.List;
import cn.oyzh.fx.xserver.client.ProtocolException;

/**
 * XC-MISC.
 *
 * <p>Xlib keeps a pool of resource ids it has not used yet and refills it by asking the server for
 * a range. Without this extension a long running client that exhausts its pool cannot get more, so
 * it is worth answering even though the server never allocates ids on the client's behalf.
 *
 * @author oyzh
 * @since 2026-10-16
 */
public final class XCMiscExtension implements Extension {

    private static final short MAJOR_VERSION = 1;
    private static final short MINOR_VERSION = 1;

    /** How many ids to hand out at a time when a client asks for a range. */
    private static final int RANGE_SIZE = 1024;

    private final XcMiscplugin plugin = new XcMiscplugin();

    @Override
    public String name() {
        return "XC-MISC";
    }

    @Override
    public byte majorOpcode() {
        return plugin.getMajorOpcode();
    }

    @Override
    public byte firstEvent() {
        return plugin.getFirstEvent();
    }

    @Override
    public byte firstError() {
        return plugin.getFirstError();
    }

    @Override
    public XProtocolPlugin plugin() {
        return plugin;
    }

    @Override
    public void handleRequest(XServer server, ClientConnection client, XRequest request) {
        if (request instanceof GetVersion version) {
            getVersion(client, version);
        } else if (request instanceof GetXIDRange range) {
            getXidRange(server, client, range);
        } else if (request instanceof GetXIDList list) {
            getXidList(server, client, list);
        } else {
            throw new IllegalArgumentException("unhandled XC-MISC request " + request.getClass());
        }
    }

    /**
     * 获取版本
     *
     * @param client 客户端
     * @param request 请求
     */
    private void getVersion(ClientConnection client, GetVersion request) {
        client.sendReply(GetVersionReply.builder()
                .sequenceNumber(client.sequenceNumber())
                .serverMajorVersion(MAJOR_VERSION)
                .serverMinorVersion(MINOR_VERSION)
                .build());
    }

    /**
     * 获取Xid范围
     *
     * @param server 服务端
     * @param client 客户端
     * @param request 请求
     */
    private void getXidRange(XServer server, ClientConnection client, GetXIDRange request) {
        int start = client.resourceIdBase() | 1;
        client.sendReply(GetXIDRangeReply.builder()
                .sequenceNumber(client.sequenceNumber())
                .startId(start)
                .count(RANGE_SIZE)
                .build());
    }

    /**
     * 获取Xid列表
     *
     * @param server 服务端
     * @param client 客户端
     * @param request 请求
     */
    private void getXidList(XServer server, ClientConnection client, GetXIDList request) {
        int count = request.getCount();
        if (count <= 0) {
            int[] empty = ints();
            client.sendReply(GetXIDListReply.builder()
                    .sequenceNumber(client.sequenceNumber())
                    .ids(empty)
                    .build());
            return;
        }
        ResourceTable table = server.resources();
        List<Integer> ids = new ArrayList<>(count);
        int candidate = client.resourceIdBase() | 1;
        int limit = client.resourceIdBase() | client.resourceIdMask();
        while (ids.size() < count && candidate <= limit) {
            if (!table.contains(candidate)) {
                ids.add(candidate);
            }
            candidate++;
        }
        if (ids.size() < count) {
            throw new ProtocolException(
                    ProtocolException.ALLOC, count,
                    "no free resource ids");
        }
        client.sendReply(GetXIDListReply.builder()
                .sequenceNumber(client.sequenceNumber())
                .ids(intsOf(ids))
                .build());
    }

    @Override
    public boolean visibleToUntrustedClients() {
        return true;
    }

}
