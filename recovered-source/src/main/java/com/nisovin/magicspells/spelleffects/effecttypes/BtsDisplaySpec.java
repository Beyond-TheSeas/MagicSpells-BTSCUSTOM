package com.nisovin.magicspells.spelleffects.effecttypes;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Parsed subset of the modern Bukkit Display entity data used by the Visual2 bridge. */
final class BtsDisplaySpec {
    static final int BLOCK = 1, ITEM = 2, TEXT = 3;
    final int type;
    String data = "";
    Vec translation = new Vec(0, 0, 0), scale = new Vec(1, 1, 1);
    Quat left = Quat.IDENTITY, right = Quat.IDENTITY;
    int duration, interpolationDelay, interpolationDuration, teleportDuration, billboard, blockLight = -1, skyLight = -1, glowColor = -1;
    float viewRange = 64, width, height, shadowRadius, shadowStrength;
    boolean glowing;
    int itemTransform, customModelData, textLineWidth = 200, textBackground = 0x40000000, textOpacity = -1, textFlags, textAlignment;
    final List<Delayed> delayed = new ArrayList<Delayed>();

    private BtsDisplaySpec(int type) { this.type = type; }

    static BtsDisplaySpec from(ConfigurationSection section, int fallbackDuration, double fallbackRange) {
        int type = displayType(section.getString("entity", ""));
        if (type == 0) return null;
        BtsDisplaySpec spec = new BtsDisplaySpec(type);
        spec.duration = Math.max(0, section.getInt("duration", fallbackDuration));
        spec.viewRange = (float) number(section.get("view-range"), fallbackRange > 0 ? fallbackRange : 64);
        spec.width = (float) number(section.get("display-width"), number(section.get("width"), 0));
        spec.height = (float) number(section.get("display-height"), number(section.get("height"), 0));
        spec.shadowRadius = (float) number(section.get("shadow-radius"), 0);
        spec.shadowStrength = (float) number(section.get("shadow-strength"), 1);
        spec.interpolationDelay = ticks(section.get("interpolation-delay"));
        spec.interpolationDuration = ticks(section.get("interpolation-duration"));
        spec.teleportDuration = Math.min(59, ticks(section.get("teleport-duration")));
        spec.billboard = billboard(section.getString("billboard", "fixed"));
        spec.glowing = section.getBoolean("glowing", false);
        spec.glowColor = color(section.get("glow-color-override"), -1);
        ConfigurationSection brightness = section.getConfigurationSection("brightness");
        if (brightness != null) { spec.blockLight = clamp((int)number(brightness.get("block"), -1), -1, 15); spec.skyLight = clamp((int)number(brightness.get("sky"), -1), -1, 15); }
        ConfigurationSection transform = section.getConfigurationSection("transformation");
        if (transform != null) {
            spec.translation = vector(transform.get("translation"), spec.translation);
            spec.scale = vector(transform.get("scale"), spec.scale);
            spec.left = quaternion(transform.get("left-rotation"), spec.left);
            spec.right = quaternion(transform.get("right-rotation"), spec.right);
        }
        if (type == BLOCK) spec.data = material(section.getString("block", "minecraft:air"));
        if (type == ITEM) { spec.data = material(itemBase(section.getString("item", "minecraft:air"))); spec.itemTransform = itemTransform(section.getString("item-display-transform", "fixed")); spec.customModelData = customModelData(section.getString("item", "")); }
        if (type == TEXT) {
            spec.data = miniMessage(section.getString("text", "")); spec.textLineWidth = clamp(section.getInt("line-width", 200), 1, 4096); spec.textBackground = color(section.get("background"), 0x40000000); spec.textOpacity = section.contains("text-opacity") ? clamp(section.getInt("text-opacity"), 0, 255) : -1;
            if (section.getBoolean("see-through", false)) spec.textFlags |= 1; if (section.getBoolean("shadow", false)) spec.textFlags |= 2; if (section.getBoolean("default-background", false)) spec.textFlags |= 4;
            String alignment = section.getString("alignment", "center").toLowerCase(Locale.ROOT); spec.textAlignment = "left".equals(alignment) ? 0 : "right".equals(alignment) ? 2 : 1;
        }
        ConfigurationSection delayed = section.getConfigurationSection("delayed-entity-data");
        if (delayed != null) readDelayed(delayed, spec);
        return spec;
    }

    private static void readDelayed(ConfigurationSection section, BtsDisplaySpec target) {
        for (String key : section.getKeys(false)) {
            ConfigurationSection value = section.getConfigurationSection(key); if (value == null) continue;
            ConfigurationSection entity = value.getConfigurationSection("entity-data"); if (entity == null) entity = value.getConfigurationSection("data"); if (entity == null) continue;
            BtsDisplaySpec update = apply(entity, target); 
            target.delayed.add(new Delayed(ticks(value.get("delay")), Math.max(1, ticks(value.get("interval"))), Math.max(1, value.getInt("iterations", 1)), update));
        }
    }

    private static BtsDisplaySpec apply(ConfigurationSection section, BtsDisplaySpec base) {
        BtsDisplaySpec spec = base.copy();
        if (section.contains("interpolation-delay")) spec.interpolationDelay = ticks(section.get("interpolation-delay"));
        if (section.contains("interpolation-duration")) spec.interpolationDuration = ticks(section.get("interpolation-duration"));
        if (section.contains("teleport-duration")) spec.teleportDuration = Math.min(59, ticks(section.get("teleport-duration")));
        ConfigurationSection transform = section.getConfigurationSection("transformation");
        if (transform != null) { spec.translation=vector(transform.get("translation"),spec.translation); spec.scale=vector(transform.get("scale"),spec.scale); spec.left=quaternion(transform.get("left-rotation"),spec.left); spec.right=quaternion(transform.get("right-rotation"),spec.right); }
        if (spec.type == TEXT) { if(section.contains("text"))spec.data=miniMessage(section.getString("text")); if(section.contains("line-width"))spec.textLineWidth=clamp(section.getInt("line-width"),1,4096); if(section.contains("background"))spec.textBackground=color(section.get("background"),spec.textBackground); }
        return spec;
    }

    private BtsDisplaySpec copy() {
        BtsDisplaySpec result=new BtsDisplaySpec(type); result.data=data; result.translation=translation; result.scale=scale; result.left=left; result.right=right; result.duration=duration; result.interpolationDelay=interpolationDelay; result.interpolationDuration=interpolationDuration; result.teleportDuration=teleportDuration; result.billboard=billboard; result.blockLight=blockLight; result.skyLight=skyLight; result.glowColor=glowColor; result.viewRange=viewRange; result.width=width; result.height=height; result.shadowRadius=shadowRadius; result.shadowStrength=shadowStrength; result.glowing=glowing; result.itemTransform=itemTransform; result.customModelData=customModelData; result.textLineWidth=textLineWidth; result.textBackground=textBackground; result.textOpacity=textOpacity; result.textFlags=textFlags; result.textAlignment=textAlignment; return result;
    }

    static int displayType(String entity) { if ("block_display".equalsIgnoreCase(entity)) return BLOCK; if ("item_display".equalsIgnoreCase(entity)) return ITEM; if ("text_display".equalsIgnoreCase(entity)) return TEXT; return 0; }
    private static int ticks(Object value) { return Math.max(0, (int)Math.round(number(value, 0))); }
    private static int clamp(int value,int low,int high){return Math.max(low,Math.min(high,value));}
    private static String material(String value) { String result=value==null?"minecraft:air":value.trim().toLowerCase(Locale.ROOT); int bracket=result.indexOf('['); if(bracket>=0) result=result.substring(0,bracket); return result.startsWith("minecraft:")?result.substring(10):result; }
    private static String itemBase(String value) { int components=value.indexOf('{'); return components < 0 ? value : value.substring(0, components); }
    private static int customModelData(String item) { java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("custom-model-data\\s*[:=]\\s*(\\d+)",java.util.regex.Pattern.CASE_INSENSITIVE).matcher(item); return matcher.find()?Integer.parseInt(matcher.group(1)):0; }
    private static int itemTransform(String value) { String name=value.toLowerCase(Locale.ROOT).replace("_", ""); if("ground".equals(name))return 1;if("gui".equals(name))return 2;if("head".equals(name))return 3;if("thirdperson righthand".equals(name))return 4;if("thirdperson lefthand".equals(name))return 5;if("firstperson righthand".equals(name))return 6;if("firstperson lefthand".equals(name))return 7;return 0; }
    private static int billboard(String value) { String name=value.toLowerCase(Locale.ROOT); return "center".equals(name)?1:"vertical".equals(name)?2:"horizontal".equals(name)?3:0; }
    private static Vec vector(Object value, Vec fallback) {
        if(value instanceof ConfigurationSection){ConfigurationSection s=(ConfigurationSection)value;return new Vec(number(s.get("x"),fallback.x),number(s.get("y"),fallback.y),number(s.get("z"),fallback.z));}
        if(value instanceof List){List list=(List)value;if(list.size()>=3)return new Vec(number(list.get(0),fallback.x),number(list.get(1),fallback.y),number(list.get(2),fallback.z));}
        String[] values=String.valueOf(value).replace("[","").replace("]","").split("[, ]+"); return values.length>=3?new Vec(number(values[0],fallback.x),number(values[1],fallback.y),number(values[2],fallback.z)):fallback;
    }
    private static Quat quaternion(Object value, Quat fallback) {
        if(value instanceof ConfigurationSection){ConfigurationSection s=(ConfigurationSection)value;if(s.contains("angle")){Vec axis=vector(s.get("axis"),new Vec(0,1,0));double radians=Math.toRadians(number(s.get("angle"),0))/2;double length=Math.sqrt(axis.x*axis.x+axis.y*axis.y+axis.z*axis.z);return length==0?fallback:new Quat((float)(axis.x/length*Math.sin(radians)),(float)(axis.y/length*Math.sin(radians)),(float)(axis.z/length*Math.sin(radians)),(float)Math.cos(radians));}return new Quat((float)number(s.get("x"),fallback.x),(float)number(s.get("y"),fallback.y),(float)number(s.get("z"),fallback.z),(float)number(s.get("w"),fallback.w)).normalized();}
        if(value instanceof List){List list=(List)value;if(list.size()>=4)return new Quat((float)number(list.get(0),fallback.x),(float)number(list.get(1),fallback.y),(float)number(list.get(2),fallback.z),(float)number(list.get(3),fallback.w)).normalized();}
        String[] values=String.valueOf(value).replace("[","").replace("]","").split("[, ]+"); return values.length>=4?new Quat((float)number(values[0],fallback.x),(float)number(values[1],fallback.y),(float)number(values[2],fallback.z),(float)number(values[3],fallback.w)).normalized():fallback;
    }
    private static double number(Object value,double fallback){try{return Expression.parse(String.valueOf(value)).value();}catch(Exception ignored){return fallback;}}
    private static int color(Object value,int fallback){if(value==null)return fallback;String text=String.valueOf(value).replace("#","").replace("0x","");try{return (int)Long.parseLong(text,16);}catch(Exception ignored){return fallback;}}
    private static String miniMessage(String text) { String result=text; String[][] colors={{"black","0"},{"dark_blue","1"},{"dark_green","2"},{"dark_aqua","3"},{"dark_red","4"},{"dark_purple","5"},{"gold","6"},{"gray","7"},{"dark_gray","8"},{"blue","9"},{"green","a"},{"aqua","b"},{"red","c"},{"light_purple","d"},{"yellow","e"},{"white","f"},{"bold","l"},{"italic","o"},{"underlined","n"},{"strikethrough","m"},{"reset","r"}};for(String[] color:colors)result=result.replace("<"+color[0]+">","§"+color[1]).replace("</"+color[0]+">","");return ChatColor.translateAlternateColorCodes('&',result.replace("<newline>","\n")); }

    static final class Vec { final double x,y,z; Vec(double x,double y,double z){this.x=x;this.y=y;this.z=z;} }
    static final class Quat { static final Quat IDENTITY=new Quat(0,0,0,1); final float x,y,z,w; Quat(float x,float y,float z,float w){this.x=x;this.y=y;this.z=z;this.w=w;} Quat normalized(){float n=(float)Math.sqrt(x*x+y*y+z*z+w*w);return n==0?IDENTITY:new Quat(x/n,y/n,z/n,w/n);} }
    static final class Delayed { final int delay,interval,iterations; final BtsDisplaySpec update; Delayed(int delay,int interval,int iterations,BtsDisplaySpec update){this.delay=delay;this.interval=interval;this.iterations=iterations;this.update=update;} }
    private static final class Expression { private final String s; private int p; private Expression(String s){java.util.regex.Matcher m=java.util.regex.Pattern.compile("rand\\(([-+0-9.eE]+),\\s*([-+0-9.eE]+)\\)").matcher(s);StringBuffer out=new StringBuffer();while(m.find()){double low=Double.parseDouble(m.group(1)),high=Double.parseDouble(m.group(2));m.appendReplacement(out,Double.toString(low+Math.random()*(high-low)));}m.appendTail(out);this.s=out.toString();}static Expression parse(String value){return new Expression(value);}double value(){double v=term();while(true){skip();if(p>=s.length())return v;char c=s.charAt(p++);if(c=='+')v+=term();else if(c=='-')v-=term();else throw new IllegalArgumentException();}}double term(){double v=factor();while(true){skip();if(p>=s.length()||"*/".indexOf(s.charAt(p))<0)return v;char c=s.charAt(p++);double n=factor();v=c=='*'?v*n:v/n;}}double factor(){skip();if(p<s.length()&&s.charAt(p)=='('){p++;double v=value();skip();if(p>=s.length()||s.charAt(p++)!=')')throw new IllegalArgumentException();return v;}int start=p;if(p<s.length()&&(s.charAt(p)=='+'||s.charAt(p)=='-'))p++;while(p<s.length()&&"0123456789.eE".indexOf(s.charAt(p))>=0)p++;return Double.parseDouble(s.substring(start,p));}void skip(){while(p<s.length()&&Character.isWhitespace(s.charAt(p)))p++;}}
}
