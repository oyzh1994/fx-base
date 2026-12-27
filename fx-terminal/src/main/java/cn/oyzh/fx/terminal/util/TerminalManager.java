package cn.oyzh.fx.terminal.util;

import cn.oyzh.common.util.ArrayUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.ClassUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.fx.terminal.command.TerminalCommandHandler;
import cn.oyzh.fx.terminal.standard.HelpTerminalCommandHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 终端管理类
 *
 * @author oyzh
 * @since 2023-10-09
 */
public class TerminalManager {

    /**
     * 命令处理器列表
     * key: 终端名称 value: 命令处理器列表
     */
    private static final Map<String, List<TerminalCommandHandler<?, ?>>> COMMAND_HANDLERS = HashMap.newHashMap(128);

    /**
     * 处理器加载操作列表
     * key: 终端名称 value: 操作器
     */
    private static final Map<String, Runnable> LOAD_HANDLES = HashMap.newHashMap(2);

    //    /**
    //     * 处理器加载标记列表
    //     * key: 终端名称 value: 标记
    //     */
    //    private static final Map<String, Boolean> LOAD_FLAGS = HashMap.newHashMap(2);

    /**
     * 设置加载操作
     *
     * @param name        终端名称
     * @param loadHandler 加载操作
     */
    public static void setLoadHandler(String name, Runnable loadHandler) {
        LOAD_HANDLES.put(name, loadHandler);
    }

    //    /**
    //     * 获取加载操作
    //     *
    //     * @param name 终端名称
    //     * @return 加载操作
    //     */
    //    public static Runnable getLoadHandler(String name) {
    //        return LOAD_HANDLES.get(name);
    //    }

    /**
     * 加载处理器
     *
     * @param name 终端名称
     */
    private static void doLoadHandler(String name) {
        //        if (!LOAD_FLAGS.contains(name)) {
        //            return;
        //        }
        Runnable loadHandler = LOAD_HANDLES.remove(name);
        if (loadHandler == null) {
            return;
        }
        //        try {
        loadHandler.run();
        //        } catch (Exception ex) {
        //            LOAD_FLAGS.r(name, false);
        //            setLoadHandler(name, loadHandler);
        //            ex.printStackTrace();
        //            JulLog.warn("doLoadHandler error", ex);
        //            throw new RuntimeException("doLoadHandler error", ex);
        //        }
    }

    /**
     * 列表命令处理器
     *
     * @param name 终端名称
     * @return 命令处理器列表
     */
    public static Collection<TerminalCommandHandler<?, ?>> listHandler(String name) {
        doLoadHandler(name);
        List<TerminalCommandHandler<?, ?>> handlers = COMMAND_HANDLERS.get(name);
        return new ArrayList<>(handlers != null ? handlers : Collections.emptyList());
    }

    /**
     * 注册命令处理器
     *
     * @param name                终端名称
     * @param commandHandlerClass 处理器类
     */
    public static void registerHandler(String name, Class<? extends TerminalCommandHandler<?, ?>> commandHandlerClass) {
        try {
            if (findHandler(name, commandHandlerClass) != null) {
                JulLog.warn("commandHandlerClass:{} is registered", commandHandlerClass);
                return;
            }
            TerminalCommandHandler<?, ?> object = ClassUtil.newInstance(commandHandlerClass);
            registerHandler(name, object);
            if (object != null) {
                JulLog.info("registerHandler success, commandHandlerClass:{}", commandHandlerClass);
            } else {
                JulLog.warn("registerHandler fail, commandHandlerClass:{}", commandHandlerClass);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("registerHandler error commandHandlerClass:{}", commandHandlerClass, ex);
        }
    }

    /**
     * 注册命令处理器
     *
     * @param name           终端名称
     * @param commandHandler 处理器
     */
    public static void registerHandler(String name, TerminalCommandHandler<?, ?> commandHandler) {
        try {
            if (commandHandler != null) {
                List<TerminalCommandHandler<?, ?>> list = COMMAND_HANDLERS.computeIfAbsent(name, k -> new ArrayList<>());
                list.add(commandHandler);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("registerHandler error commandHandler:{}", commandHandler.getClass(), ex);
        }
    }

    /**
     * 寻找命令处理器
     *
     * @param name                终端名称
     * @param commandHandlerClass 处理器类
     * @param <T> 泛型类型
     * @return 处理器
     */
    public static <T extends TerminalCommandHandler<?, ?>> T findHandler(String name, Class<?> commandHandlerClass) {
        try {
            if (commandHandlerClass != null) {
                Collection<TerminalCommandHandler<?, ?>> handlers = listHandler(name);
                for (TerminalCommandHandler<?, ?> commandHandler : handlers) {
                    if (commandHandler != null && commandHandler.getClass() == commandHandlerClass) {
                        return (T) commandHandler;
                    }
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("findHandlers error commandHandlerClass:{}", commandHandlerClass, ex);
        }
        return null;
    }

    /**
     * 寻找帮助命令处理器
     *
     * @param name 终端名称
     * @param <T> 泛型类型
     * @return 处理器
     */
    public static <T extends TerminalCommandHandler<?, ?>> T findHelpTerminalHandler(String name) {
        try {
            Collection<TerminalCommandHandler<?, ?>> handlers = listHandler(name);
            for (TerminalCommandHandler<?, ?> commandHandler : handlers) {
                if (commandHandler != null && HelpTerminalCommandHandler.class.isAssignableFrom(commandHandler.getClass())) {
                    return (T) commandHandler;
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 获取命令处理器
     *
     * @param name  终端名称
     * @param input 输入
     * @return 命令处理器
     */
    public static TerminalCommandHandler<?, ?> findHandler(String name, String input) {
        try {
            if (input != null) {
                String[] words = TerminalUtil.split(input);
                TerminalCommandHandler<?, ?> handler = findHandler(name, words);
                if (handler != null) {
                    return handler;
                }
                // 兼容help;、clear;这类以分号结尾的终端内置命令
                String content = input.trim();
                if (content.endsWith(";")) {
                    return findHandler(name, TerminalUtil.split(content.substring(0, content.length() - 1)));
                }
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("findHandler error input:{}", input, ex);
        }
        return null;
    }

    /**
     * 获取命令处理器
     *
     * @param name  终端名称
     * @param words 输入词组
     * @return 命令处理器
     */
    private static TerminalCommandHandler<?, ?> findHandler(String name, String[] words) {
        if (ArrayUtil.isEmpty(words) || StringUtil.isBlank(words[0])) {
            return null;
        }
        Collection<TerminalCommandHandler<?, ?>> handlers = listHandler(name);
        List<TerminalCommandHandler<?, ?>> list = handlers.stream().filter(s -> StringUtil.equalsIgnoreCase(s.commandName(), words[0])).toList();
        if (!list.isEmpty()) {
            if (words.length >= 2) {
                // 寻找完全匹配的命令
                List<TerminalCommandHandler<?, ?>> list1 = list.stream().filter(s -> StringUtil.equalsIgnoreCase(s.commandSubName(), words[1])).toList();
                if (!list1.isEmpty()) {
                    return list1.getFirst();
                }
                // 寻找模板的命令
                list1 = list.stream().filter(s -> StringUtil.isNotBlank(s.commandSubName())
                        && s.commandSubName().matches(".*<[^>]+>.*")).toList();
                if (!list1.isEmpty()) {
                    return list1.getFirst();
                }
                // 寻找最接近的命令
                double corr = 1.0;
                TerminalCommandHandler<?, ?> terminalCommandHandler = null;
                for (TerminalCommandHandler<?, ?> handler : list) {
                    if (StringUtil.isBlank(handler.commandSubName())) {
                        continue;
                    }
                    double corr1 = TextUtil.clacCorr(handler.commandSubName(), words[1]);
                    if (corr1 > corr) {
                        corr = corr1;
                        terminalCommandHandler = handler;
                    }
                }
                if (terminalCommandHandler != null) {
                    return terminalCommandHandler;
                }
            }
            if (words.length == 1) {
                return list.getFirst();
            }
            // 无子命令名的处理器允许携带参数，例如clear -his
            List<TerminalCommandHandler<?, ?>> plainHandlers = list.stream()
                    .filter(s -> StringUtil.isBlank(s.commandSubName())).toList();
            if (!plainHandlers.isEmpty()) {
                return plainHandlers.getFirst();
            }
        }
        return null;
    }

    /**
     * 寻找命令处理器
     *
     * @param name        终端名称
     * @param commandText 命令内容
     * @param matchType   匹配类型 1: 命令开头匹配内容 2: 命令匹配内容 3: 命令开头匹配内容或者内容开始匹配命令
     * @return 命令处理器列表
     */
    public static List<TerminalCommandHandler<?, ?>> findHandlers(String name, String commandText, int matchType) {
        try {
            Collection<TerminalCommandHandler<?, ?>> handlers = listHandler(name);
            List<TerminalCommandHandler<?, ?>> commands = new ArrayList<>(handlers.size());
            for (TerminalCommandHandler<?, ?> value : handlers) {
                String command = value.commandFullName();
                if (matchType == 1 && StringUtil.startWithIgnoreCase(command, commandText)) {
                    commands.add(value);
                } else if (matchType == 2 && StringUtil.equalsIgnoreCase(command, commandText)) {
                    commands.add(value);
                } else if (matchType == 3 && (StringUtil.startWithIgnoreCase(command, commandText) || StringUtil.startWithIgnoreCase(commandText, command))) {
                    commands.add(value);
                }
            }
            return commands.stream().sorted(Comparator.comparing(TerminalCommandHandler::commandFullName)).collect(Collectors.toList());
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.warn("findHandlers error commandText:{} matchType:{}", commandText, matchType, ex);
        }
        return Collections.emptyList();
    }
}
