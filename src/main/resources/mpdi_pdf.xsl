<?xml version='1.0' encoding='utf-8' ?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform" xmlns:fo="http://www.w3.org/1999/XSL/Format">
	
	<xsl:output method="xml" indent="yes"/>
	
	<xsl:key name="itemGroupKey" match="item" use="lzf_id"/>
	
	<xsl:attribute-set name="TopBorder">
		<xsl:attribute name="border-top">solid 0.2mm black</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="UnderlineBorder">
		<xsl:attribute name="border-bottom">solid 0.2mm black</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="BlueText">
		<xsl:attribute name="color">#0000FF</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="RedText">
		<xsl:attribute name="color">#FF0000</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="FullBorder">
		<xsl:attribute name="border">solid 0.2mm black</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="StdCell">
		<xsl:attribute name="padding">0.5mm 0.5mm 0.5mm 0.5mm</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="StdBlk">
		<xsl:attribute name="wrap-option">wrap</xsl:attribute>
		<xsl:attribute name="linefeed-treatment">preserve</xsl:attribute>
		<xsl:attribute name="white-space-collapse">false</xsl:attribute>
		<xsl:attribute name="white-space-treatment">preserve</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="BGExempt">
		<xsl:attribute name="background-color">#e8ae00</xsl:attribute>
		<xsl:attribute name="color">#ffffff</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="BGFail">
		<xsl:attribute name="background-color">#af0003</xsl:attribute>
		<xsl:attribute name="color">#ffffff</xsl:attribute>
	</xsl:attribute-set>
	<xsl:attribute-set name="BGPass">
		<xsl:attribute name="background-color">#03af00</xsl:attribute>
		<xsl:attribute name="color">#ffffff</xsl:attribute>
	</xsl:attribute-set>
	<xsl:decimal-format name="dollar" decimal-separator="." grouping-separator=","/>
	<xsl:decimal-format name="integer" decimal-separator="." grouping-separator=","/>
	<xsl:template match="InspectionPDF">
		<fo:root>
			<fo:layout-master-set>
				<fo:simple-page-master master-name="portrait" page-height="11in" page-width="8.5in" margin="5mm">
					<fo:region-body region-name="xsl-region-body" margin-bottom="10mm" margin-top="47mm" />
					<fo:region-before region-name="xsl-region-before" extent="47mm"/>
					<fo:region-after region-name="xsl-region-after" extent="5mm"/>
				</fo:simple-page-master>
			</fo:layout-master-set>

			<fo:page-sequence master-reference="portrait" initial-page-number="1">
				
				<fo:static-content flow-name="xsl-region-before">

					<fo:block font-size="9pt" margin-top="1em">
						<fo:table border="none" border-collapse="collapse" width="100%" table-layout="fixed">
						<fo:table-column column-width="65.3mm" />
						<fo:table-column  />
						<fo:table-column column-width="65.3mm" />
						<fo:table-column  />
							<fo:table-column column-width="65.3mm" />
							<fo:table-body >
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell" >
									<fo:block xsl:use-attribute-sets="StdBlk" >
										<fo:external-graphic src="classpath:JLG_logo.png" content-height="scale-to-fit"  content-width="25mm" />
										</fo:block>	
									</fo:table-cell>
									
									<fo:table-cell xsl:use-attribute-sets="StdCell" number-columns-spanned="3" font-size="11pt" >
										<fo:block xsl:use-attribute-sets="StdBlk" text-align="center"   >Electronic Machine Inspection Form</fo:block>		
										<fo:block xsl:use-attribute-sets="StdBlk" text-align="center" ><xsl:value-of select="machineMake"/></fo:block>
									</fo:table-cell>
									
									<fo:table-cell xsl:use-attribute-sets="StdCell" >
										<fo:block xsl:use-attribute-sets="StdBlk" ></fo:block>								
									</fo:table-cell>
								</fo:table-row>
							
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell" >
										<fo:block xsl:use-attribute-sets="StdBlk" ></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell" >
										<fo:block xsl:use-attribute-sets="StdBlk" >JLG Account Holder Name &amp; Address</fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell" >
										<fo:block xsl:use-attribute-sets="StdBlk" ></fo:block>								
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk" margin-top="1mm">Serial No: <xsl:value-of select="serialNumber"/></fo:block>								
									</fo:table-cell><fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk" margin-top="1mm"><xsl:value-of select="customerName"/></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk" margin-top="1mm">JLG Industries Inc.</fo:block>								
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">Asset No: <xsl:value-of select="assetNumber"/></fo:block>		
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="customerAddress1"/></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">1 JLG Drive</fo:block>								
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">Machine Model: <xsl:value-of select="machineModel"/></fo:block>		
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="customerAddress2"/></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">McConnellsburg, PA 17233</fo:block>								
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">Hourmeter Reading: <xsl:value-of select="hourMeterReading"/></fo:block>												
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"></fo:block>								
									</fo:table-cell>
								</fo:table-row>
								<fo:table-row >
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk">Inspection Date: <xsl:value-of select="inspectionDate"/></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"></fo:block>								
									</fo:table-cell>
									<fo:table-cell><fo:block></fo:block></fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell UnderlineBorder" >
										<fo:block xsl:use-attribute-sets="StdBlk"></fo:block>								
									</fo:table-cell>
								</fo:table-row>
							</fo:table-body >
						</fo:table>
					</fo:block>
				</fo:static-content>

				<fo:static-content flow-name="xsl-region-after">
					<fo:block font-size="8pt" margin-top="1em">
						<fo:table border="none" border-collapse="collapse" width="100%" table-layout="fixed">
							<fo:table-column column-width="50%"/>
							<fo:table-column column-width="50%"/>
							<fo:table-body>
								<fo:table-cell xsl:use-attribute-sets="StdCell" text-align="left"  >
									<fo:block >Page <fo:page-number/> of <fo:page-number-citation ref-id="end"/></fo:block>
								</fo:table-cell>
								<fo:table-cell xsl:use-attribute-sets="StdCell" text-align="right"  >
									<fo:block ><xsl:value-of select="form_id"/></fo:block>	
								</fo:table-cell>
							</fo:table-body>
						</fo:table>
					</fo:block>
				</fo:static-content>

				<fo:flow flow-name="xsl-region-body">
				
					<fo:block font-size="10pt">
						<fo:block xsl:use-attribute-sets="StdBlk" font-size="8pt">All inspections are to be performed by a person qualified for the make and model of mobile work platform.</fo:block>	
						<fo:block xsl:use-attribute-sets="StdBlk" font-size="8pt">Check each item below. (Refer to Operation and Safety and Service and Maintenance Manuals for specific information regarding inspection procedures and criteria.) Indicate in the appropriate space as each item has been performed. If the item is found to be not acceptable, record each discrepancy. Correct all discrepancies prior to placing the machine back into service.</fo:block>	
						<fo:block xsl:use-attribute-sets="StdBlk" font-size="8pt" space-before="2em" background-color="#f37120" color="#f37120">.</fo:block>
						
						<fo:table border="none" border-collapse="collapse" width="100%" table-layout="fixed" space-before="1em">
							<fo:table-column />
							<fo:table-column column-width="55mm"/>
							<fo:table-column column-width="40mm"/>

							<fo:table-header>
								<fo:table-row background-color="#f37120" color="#ffffff" font-weight="bold">
									<fo:table-cell xsl:use-attribute-sets="StdCell">
										<fo:block>Question</fo:block>
									</fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell">
										<fo:block>User Input</fo:block>
									</fo:table-cell>
									<fo:table-cell xsl:use-attribute-sets="StdCell" text-align="center">
										<fo:block>Status</fo:block>
									</fo:table-cell>
								</fo:table-row>
							</fo:table-header>

							<fo:table-body>
								<!--
								<fo:table-row background-color="#f37120" color="#ffffff">
										<fo:table-cell xsl:use-attribute-sets="StdCell" number-columns-spanned="2" >
											<fo:block xsl:use-attribute-sets="StdBlk"><xsl:text></xsl:text></fo:block>								
										</fo:table-cell>
								</fo:table-row>
								--> 
								
								<xsl:for-each select="items/item"> <!-- [count(. | key('itemGroupKey', lzf_id)[1]) = 1] -->												
									<!-- xsl:for-each select="key('itemGroupKey', lzf_id)" -->
									<!--	<xsl:sort select="itemText" /> -->
									<xsl:variable name="bgclr">
								        <xsl:choose>
								            <xsl:when test="position() mod 2">#EEF0F2</xsl:when>
								            <xsl:otherwise>#FFFFFF</xsl:otherwise>
								        </xsl:choose>
								    </xsl:variable>
								    
										<fo:table-row background-color="{$bgclr}">
											<!--
											<xsl:if test="position() mod 2">
												<xsl:attribute name="background-color">
													<xsl:text>#EEF0F2</xsl:text>
												</xsl:attribute>
											</xsl:if>
											-->
											<fo:table-cell xsl:use-attribute-sets="StdCell" >
												<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="itemText"/></fo:block>
											</fo:table-cell>
											<fo:table-cell xsl:use-attribute-sets="StdCell">
												<fo:block><xsl:value-of select="inputValue"/></fo:block>
											</fo:table-cell>
											<fo:table-cell xsl:use-attribute-sets="StdCell" text-align="center">
												<xsl:choose >
													<xsl:when test = "resultCode = 'P'"> 
														<fo:block xsl:use-attribute-sets="StdBlk BGPass" ><xsl:value-of select="result"/></fo:block>								
													</xsl:when>
													<xsl:when test = "resultCode = 'F'"> 
														<fo:block xsl:use-attribute-sets="StdBlk BGFail" ><xsl:value-of select="result"/></fo:block>								
													</xsl:when>
													<xsl:when test = "resultCode = 'D'" > 
														<fo:block xsl:use-attribute-sets="StdBlk BGExempt" ><xsl:value-of select="result"/></fo:block>
													</xsl:when>
													<xsl:when test = "resultCode = 'N'"> 
														<fo:block xsl:use-attribute-sets="StdBlk BGPass" ><xsl:value-of select="result"/></fo:block>								
													</xsl:when>
													<xsl:otherwise >
														<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="result"/></fo:block>								
													</xsl:otherwise>
												</xsl:choose>
											</fo:table-cell>
										</fo:table-row>
									<!-- /xsl:for-each --> 
							  
								</xsl:for-each>
							
							</fo:table-body>
						</fo:table>
						
						
						<!-- Required Pics -->
						<xsl:if test="count(itemPhotos/photo) > 0">
							<fo:block xsl:use-attribute-sets="StdBlk" background-color="#f37120" color="#ffffff" space-before="2em" >Inspection Photos</fo:block>	
							<fo:table border="none" border-collapse="collapse" width="100%" table-layout="fixed">
								<!--<fo:table-column column-width="40mm"/>-->
								<fo:table-column width="50%" />
								<fo:table-column width="50%" />
								
								<fo:table-body>
									<xsl:for-each select="itemPhotos/photo">
										<xsl:variable name="pos" select="position()"/>
										<fo:table-cell xsl:use-attribute-sets="StdCell FullBorder" >
											<xsl:if test="not($pos mod 2)">
												<xsl:attribute name="ends-row">true</xsl:attribute>
											</xsl:if>
											
											<fo:block keep-together.within-page="always">
												<fo:block xsl:use-attribute-sets="StdBlk"></fo:block>								
												<fo:block text-align="center">
													<!-- xsl:if test="photo != ''"> -->
													<fo:external-graphic>
														<xsl:attribute name="src">
															<xsl:text>url('data:image/jpeg;base64,</xsl:text>
															<xsl:value-of select="base64Photo"/>
															<xsl:text>')</xsl:text>
														</xsl:attribute>
														<xsl:attribute name="content-width">scale-to-fit</xsl:attribute>		
														<xsl:attribute name="content-height">65mm</xsl:attribute>
													</fo:external-graphic>
													<!-- /xsl:if > -->
												</fo:block>
											</fo:block>
										</fo:table-cell>
									
									</xsl:for-each>
							
									<xsl:apply-templates select="itemPhotos" mode="inspection_pics" />
							
								</fo:table-body>
							</fo:table>
						</xsl:if>
																
					</fo:block> 
					<fo:block id="end"/>
				</fo:flow>
			</fo:page-sequence>
		</fo:root>
	</xsl:template>
	

<!-- Add this back if needed later...
	<xsl:template match="items" mode="fails">
		 <xsl:apply-templates select="item" mode="fails"/>
	</xsl:template>

	<xsl:template match="item" mode="fails">
		<xsl:if test="resultCode != 'P'">
			<fo:table-row>
				<xsl:if test="position() mod 2">
					<xsl:attribute name="background-color">
						<xsl:text>#EEF0F2</xsl:text>
					</xsl:attribute>
				</xsl:if>
				<fo:table-cell xsl:use-attribute-sets="StdCell" >
					<fo:block xsl:use-attribute-sets="StdBlk"> <xsl:value-of select="feature_name"/> - <xsl:value-of select="item_name"/></fo:block>								
				</fo:table-cell>
				<fo:table-cell xsl:use-attribute-sets="StdCell" >
					<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="FII_FAIL_TEXT"/></fo:block>								
					<fo:block>
						<xsl:if test="FII_FAIL_PIC_BASE64 != ''">
						<fo:external-graphic>
							<xsl:attribute name="src">
								<xsl:text>url('data:image/jpeg;base64,</xsl:text>
								<xsl:value-of select="FII_FAIL_PIC_BASE64"/>
								<xsl:text>')</xsl:text>
							</xsl:attribute>
							<xsl:attribute name="content-width">scale-to-fit</xsl:attribute>		
							<xsl:attribute name="content-height">65mm</xsl:attribute>
						</fo:external-graphic>
						</xsl:if >
					</fo:block>
				</fo:table-cell>
				<fo:table-cell xsl:use-attribute-sets="StdCell" >
					<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="FII_PASS_TEXT"/></fo:block>								
					<fo:block xsl:use-attribute-sets="StdBlk"><xsl:value-of select="FII_DISP_TEXT"/></fo:block>	
					<fo:block>
						<xsl:if test="FII_DISP_PIC_BASE64!= ''">
						<fo:external-graphic>
							<xsl:attribute name="src">
								<xsl:text>url('data:image/jpeg;base64,</xsl:text>
								<xsl:value-of select="FII_DISP_PIC_BASE64"/>
								<xsl:text>')</xsl:text>
							</xsl:attribute>
							  <xsl:attribute name="content-width">scale-to-fit</xsl:attribute>		
							  <xsl:attribute name="content-height">65mm</xsl:attribute>
						</fo:external-graphic>
						</xsl:if >
					</fo:block>				
				</fo:table-cell>
			</fo:table-row>
		</xsl:if>
	</xsl:template>

	-->


</xsl:stylesheet>
