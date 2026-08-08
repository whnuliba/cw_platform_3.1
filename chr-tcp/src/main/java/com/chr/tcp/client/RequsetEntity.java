package com.chr.tcp.client;

public class RequsetEntity {
	private Object data;
	private Object bizCode;
	public Object getData() {
		return data;
	}
	public void setData(Object data) {
		this.data = data;
	}
	public Object getBizCode() {
		return bizCode;
	}
	public void setBizCode(Object bizCode) {
		this.bizCode = bizCode;
	}
	public RequsetEntity(Object data, Object bizCode) {
		super();
		this.data = data;
		this.bizCode = bizCode;
	}
	
    public RequsetEntity() {}
}
