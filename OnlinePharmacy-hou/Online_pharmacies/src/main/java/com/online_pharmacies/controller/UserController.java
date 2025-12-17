package com.online_pharmacies.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.online_pharmacies.utils.JwtUtil;
import com.online_pharmacies.utils.PasswordUtil;
import com.online_pharmacies.common.QueryPageParam;
import com.online_pharmacies.common.Result;
import com.online_pharmacies.entity.menuDomain.Menu;
import com.online_pharmacies.entity.userDomain.LoginDTO;
import com.online_pharmacies.entity.userDomain.User;
import com.online_pharmacies.entity.userDomain.UserInfoVO;
import com.online_pharmacies.service.MenuService;
import com.online_pharmacies.service.UserService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Wang
 * @since 2024-09-12
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final MenuService menuService;

    @ApiOperation("用户前台登录")
    @PostMapping("/login")
    public ResponseEntity<Result> login(@RequestBody LoginDTO loginDTO,
                                        HttpServletResponse response) {
        // 1. 参数校验
        if (StringUtils.isEmpty(loginDTO.getUserno())){
            return ResponseEntity.badRequest().body(Result.fail("账号不能为空"));
        }
        if (StringUtils.isEmpty(loginDTO.getPassword())) {
            return ResponseEntity.badRequest().body(Result.fail("密码不能为空"));
        }

        // 2. 查询用户
        User userFromDb = userService.getByUserno(loginDTO.getUserno());
        if (userFromDb == null) {
            // 返回 Result.fail，HTTP 状态码仍为 200（避免浏览器报红）
            return ResponseEntity.ok(Result.fail("账号或密码错误"));
        }
        if (userFromDb.getDeleted()) {
            // 返回 Result.fail，HTTP 状态码仍为 200
            return ResponseEntity.ok(Result.fail("该账号已注销"));
        }
        // 3. 密码验证（使用安全的密码比较方法）
        if (!PasswordUtil.matches(loginDTO.getPassword(), userFromDb.getPassword())) {
            return ResponseEntity.ok(Result.fail("账号或密码错误"));
        }
        // 4. 生成JWT token
        String token = JwtUtil.generateToken(userFromDb);
        // 5. 设置安全的HttpOnly Cookie
        ResponseCookie cookie = ResponseCookie.from("auth_token", token)
                .httpOnly(true)
                // 生产环境启用
                .secure(true)
                .path("/")
                // 7天有效期
                .maxAge(7 * 24 * 60 * 60)
                // 防止CSRF
                .sameSite("Strict")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, String.valueOf(cookie));
        // 6. 返回用户基本信息（不含敏感信息）
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(userFromDb.getId());
        userInfo.setUserno(userFromDb.getUserno());
        userInfo.setName(userFromDb.getName());
        userInfo.setSex(userFromDb.getSex());
        userInfo.setAge(userFromDb.getAge());
        userInfo.setPhone(userFromDb.getPhone());
        // 7. 返回结果
        Map<String, Object> data = new HashMap<>();
        data.put("user", userInfo);
        // 可选，如果前端需要
        data.put("token", token);
        System.out.println(data);
        return ResponseEntity.ok(Result.success(data));
    }
    @ApiOperation("管理员后台登录")
   @PostMapping("/adminlogin")
    public Result adminlogin(@RequestBody User user){
        // 1. 根据用户名查询用户
        List<User> list = userService.lambdaQuery()
                .eq(User::getUserno, user.getUserno())
                .list();
        // 2. 检查用户是否存在
        if(list.isEmpty()) {
            return Result.fail("用户名或密码错误");
        }
        User adminUser = list.get(0);
        // 4. 使用PasswordUtil验证密码
        if (!PasswordUtil.matches(user.getPassword(), adminUser.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

           if (adminUser.getRoleId() != 1 && adminUser.getRoleId() != 0) {
               return Result.fail();
           }
           List<Menu> menuList = menuService.lambdaQuery().like(Menu::getMenuRight,adminUser.getRoleId()).list();
           HashMap<String,Object> res = new HashMap<>();
           res.put("admin",adminUser);
           res.put("menu",menuList);
           return Result.success(res);
   }
    /*
     * 账号唯一性
     * */
    @GetMapping("/findByNo")
    public Result findByNo(@RequestParam String no){
        List<User> list = userService.lambdaQuery().eq(User::getUserno,no).list();
        return !list.isEmpty() ?Result.success(list):Result.fail();
    }
    @ApiOperation("获取用户结果")
    @GetMapping("/current")
    public Result getCurrentUser(@RequestHeader("Authorization") String token) {
        System.out.println("收到toke"+token);
        String jwt = token.substring(7);
        String username = JwtUtil.getUsernameFromToken(jwt);
        User user = userService.getByUserno(username);
        return Result.success(user);
    }
    @GetMapping("/listall")
    public Result listall(){
        List<User> list = userService.list();
        return Result.success(list);
    }
    /*
     * 分页+模糊查询
     * */
    @PostMapping("/listPage")
    public Result listPage(@RequestBody QueryPageParam query){
        HashMap<Object,Object> param = query.getParam();
        String name = (String)param.get("name");
        String no = (String)param.get("no");
        String roleId = (String)param.get("roleId");
        //分页
        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        //模糊查询
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(name) && !"null".equals(name)) {
            lambdaQueryWrapper.like(User::getName, name);
        }
        if(StringUtils.isNotBlank(no)) {
            lambdaQueryWrapper.like(User::getUserno, no);
        }
        if(StringUtils.isNotBlank(roleId)) {
            lambdaQueryWrapper.eq(User::getRoleId, roleId);
        }
        // 添加逻辑删除过滤条件，只查询 deleted == 0 的数据
        lambdaQueryWrapper.eq(User::getDeleted, 0);

        IPage<User> result = userService.paging(page,lambdaQueryWrapper);
        return Result.success(result.getRecords(), result.getTotal());
    }
    @PostMapping("/register")
    public Result register(@RequestBody User user){
        // 使用BCrypt加密密码
        String encryptedPassword = PasswordUtil.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        return userService.save(user) ? Result.success() : Result.fail();
    }
    @PostMapping("/updatepassword")
    public Result updatepassword(@RequestBody User user){
        // 使用BCrypt加密密码
        String encryptedPassword = PasswordUtil.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        return userService.updateById(user) ? Result.success() : Result.fail();
    }
    @PostMapping("/save")
    public Result save(@RequestBody User user){
        return userService.save(user) ? Result.success() : Result.fail();
    }
    @PostMapping("/update")
    public Result update(@RequestBody User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!user.getPassword().startsWith("$2a$") && !user.getPassword().startsWith("$2b$")) {
                user.setPassword(BCrypt.hashpw(user.getPassword(), BCrypt.gensalt()));
            }
        }
        return userService.updateById(user) ? Result.success() : Result.fail();
    }
    @GetMapping("/delete")
    public Result delete(@RequestParam String id){
        return userService.removeById(id)?Result.success():Result.fail();
    }

}
