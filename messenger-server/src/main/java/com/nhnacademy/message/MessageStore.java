package com.nhnacademy.message;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MessageStore {
    private final Map<Long, List<StoredMessage>> store = new ConcurrentHashMap<>();
    private final int maxPerRoom;

    public MessageStore(int maxPerRoom){
        this.maxPerRoom = maxPerRoom;
    }

    public void append(StoredMessage msg){
        List<StoredMessage> list = store.computeIfAbsent(msg.getRoomId(), k -> Collections.synchronizedList(new ArrayList<>()));
        synchronized (list){
            list.add(msg);

            if(list.size() > maxPerRoom){
                int remove = list.size() - maxPerRoom;
                list.subList(0, remove).clear();
            }
        }
    }

    public QueryResult query(long roomId, int limit, Long beforeMessageId){
        List<StoredMessage> list = store.getOrDefault(roomId, List.of());
        if(list.isEmpty()){
            return new QueryResult(List.of(), false);
        }

        List<StoredMessage> picked = new ArrayList<>();
        boolean hasMore = false;

        synchronized (list) {
            int startIdx = list.size() - 1; // 최신 인덱스

            if (beforeMessageId != null) {
                // beforeMessageId보다 작은 메시지들 중에서 시작점을 찾는다
                // (messageId가 증가하는 방식이므로 단순 선형 탐색)
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (list.get(i).getMessageId() < beforeMessageId) {
                        startIdx = i;
                        break;
                    }
                    if (i == 0) startIdx = -1;
                }
            }

            if (startIdx < 0) {
                return new QueryResult(List.of(), false);
            }

            for (int i = startIdx; i >= 0 && picked.size() < limit; i--) {
                picked.add(list.get(i));
            }

            // 더 남아있으면 hasMore
            int nextIndex = startIdx - picked.size();
            hasMore = nextIndex >= 0;
        }

        return new QueryResult(picked, hasMore);
    }

    public record QueryResult(List<StoredMessage> messages, boolean hasMore) {}
}
