package com.huan.im.comtroller;

import com.huan.im.dubbo.api.IRemoteGroups;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class GroupsController {
    @DubboReference
    private final IRemoteGroups remoteGroups;

    @GetMapping("/test/{id}")
    public void Test(@PathVariable("id") String id){
        Set<String> groupMembers = remoteGroups.getGroupMembers(id);
        System.out.println(groupMembers);

    }


}
